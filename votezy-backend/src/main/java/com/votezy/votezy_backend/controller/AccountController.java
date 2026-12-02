package com.votezy.votezy_backend.controller;

import com.votezy.votezy_backend.entity.*;
import com.votezy.votezy_backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final UserAccountRepository accounts;
    private final VoterRepository voters;
    private final CandidateRepository candidates;
    private final VoteRepository votes;
    private final PasswordEncoder passwords;
    private final EntityManager em;

    public AccountController(UserAccountRepository accounts, VoterRepository voters,
        CandidateRepository candidates, VoteRepository votes, PasswordEncoder passwords, EntityManager em) {
        this.accounts=accounts; this.voters=voters; this.candidates=candidates;
        this.votes=votes; this.passwords=passwords; this.em=em;
    }

    public record Registration(String name, String email, String password, String role, String party) {}
    public record Approval(Long profileId) {}
    public record AccountView(Long id, String email, String name, String party, String role,
        boolean approved, boolean active, Long profileId) {}
    private AccountView view(UserAccount a) {
        Long id = a.getVoter()!=null ? a.getVoter().getId() : a.getCandidate()!=null ? a.getCandidate().getId() : null;
        return new AccountView(a.getId(), a.getEmail(), a.getRequestedName(), a.getRequestedParty(),
            a.getRole().name(), a.isApproved(), a.isActive(), id);
    }
    private String clean(String value, int max) {
        if(value==null || value.isBlank() || value.trim().length()>max)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing or invalid input");
        return value.trim();
    }
    private ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT,msg);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> status(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", Objects.toString(ex.getReason(),"Request failed")));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,String>> duplicate(DataIntegrityViolationException ex) {
        return ResponseEntity.status(409).body(Map.of("message","Account or profile already exists, or is linked to another account"));
    }

    @PostMapping("/auth/register")
    @Transactional
    public ResponseEntity<Map<String,String>> register(@RequestBody Registration req) {
        String name=clean(req.name(),120), email=clean(req.email(),200).toLowerCase(Locale.ROOT);
        if(!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid email");
        String password=req.password();
        if(password==null || password.isBlank() || password.length()<8 || password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be at least 8 characters and no more than 72 UTF-8 bytes");
        AccountRole role;
        try { role=AccountRole.valueOf(clean(req.role(),20).toUpperCase(Locale.ROOT)); }
        catch(IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid role"); }
        if(accounts.existsByEmailIgnoreCase(email)) throw conflict("Account already exists");
        UserAccount a=new UserAccount();
        a.setEmail(email); a.setPasswordHash(passwords.encode(password)); a.setRole(role);
        a.setRequestedName(name); a.setRequestedParty(role==AccountRole.CANDIDATE ? clean(req.party(),120) : null);
        a.setApproved(false); a.setActive(true);
        accounts.saveAndFlush(a);
        return ResponseEntity.status(201).body(Map.of("message","Registration submitted. Ask the administrator to verify and approve your account."));
    }

    @GetMapping("/admin/accounts")
    @Transactional(readOnly=true)
    public List<AccountView> list() { return accounts.findAll().stream().map(this::view).toList(); }

    @PostMapping("/admin/accounts/{id}/approve")
    @Transactional
    public AccountView approve(@PathVariable Long id, @RequestBody Approval req) {
        UserAccount a=em.find(UserAccount.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(a==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found");
        if(a.isApproved()) return view(a);
        if(!a.isActive()) throw conflict("Account inactive");
        if(a.getRole()==AccountRole.VOTER) {
            Voter v;
            if(req.profileId()!=null) {
                v=em.find(Voter.class,req.profileId(),LockModeType.PESSIMISTIC_WRITE);
                if(v==null || v.getEmail()==null || !v.getEmail().equalsIgnoreCase(a.getEmail()))
                    throw conflict("Existing voter ID must match the verified email");
            } else {
                List<Voter> matches=em.createQuery("select v from Voter v where lower(v.email)=:email",Voter.class)
                    .setParameter("email",a.getEmail()).getResultList();
                if(!matches.isEmpty()) throw conflict("Existing voter found; enter the existing voter ID after identity verification");
                v=new Voter(); v.setName(a.getRequestedName()); v.setEmail(a.getEmail());
                v=voters.saveAndFlush(v);
            }
            a.setVoter(v);
        } else {
            Candidate c;
            if(req.profileId()!=null) {
                c=em.find(Candidate.class,req.profileId(),LockModeType.PESSIMISTIC_WRITE);
                if(c==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Candidate not found");
                if(!Objects.equals(c.getName(),a.getRequestedName()) || !Objects.equals(c.getParty(),a.getRequestedParty()))
                    throw conflict("Existing candidate name and party must match the registration");
            } else {
                if(!em.createQuery("select c from Candidate c where lower(c.name)=:name and lower(c.party)=:party",Candidate.class)
                    .setParameter("name",a.getRequestedName().toLowerCase(Locale.ROOT))
                    .setParameter("party",a.getRequestedParty().toLowerCase(Locale.ROOT)).getResultList().isEmpty())
                    throw conflict("Existing candidate found; enter the verified candidate ID");
                c=new Candidate(); c.setName(a.getRequestedName()); c.setParty(a.getRequestedParty());
                c=candidates.saveAndFlush(c);
            }
            a.setCandidate(c);
        }
        a.setApproved(true); accounts.saveAndFlush(a); return view(a);
    }

    @GetMapping("/account/me")
    @Transactional(readOnly=true)
    public Map<String,Object> me(@AuthenticationPrincipal Jwt jwt) {
        Number id=jwt.getClaim("userId");
        UserAccount a=accounts.findById(id.longValue()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Account unavailable"));
        if(!a.isActive() || !a.isApproved() || !a.getRole().name().equals(jwt.getClaimAsString("role")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account not approved or inactive");
        Map<String,Object> result=new LinkedHashMap<>(); result.put("account",view(a));
        if(a.getVoter()!=null) result.put("hasVoted",votes.existsByVoterId(a.getVoter().getId()));
        return result;
    }
}