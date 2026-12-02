package com.votezy.votezy_backend.controller;

import com.votezy.votezy_backend.entity.*;
import com.votezy.votezy_backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/votes")
public class VoteController {
    private final VoteRepository voteRepository;
    private final UserAccountRepository accounts;
    private final EntityManager em;
    public VoteController(VoteRepository voteRepository, UserAccountRepository accounts, EntityManager em) {
        this.voteRepository=voteRepository; this.accounts=accounts; this.em=em;
    }
    public record CastRequest(Long candidateId) {}
    @PostMapping("/cast")
    @Transactional
    public ResponseEntity<Map<String,String>> castVote(@RequestBody CastRequest request, @AuthenticationPrincipal Jwt jwt) {
        Number id=jwt.getClaim("userId");
        UserAccount account=accounts.findById(id.longValue()).orElse(null);
        if(account==null || account.getRole()!=AccountRole.VOTER || !account.isActive() || !account.isApproved() || account.getVoter()==null)
            return ResponseEntity.status(403).body(Map.of("message","Approved voter account required"));
        Long voterId=account.getVoter().getId();
        // Serialize simultaneous submissions for the same voter in the database.
        if(em.find(Voter.class,voterId,LockModeType.PESSIMISTIC_WRITE)==null)
            return ResponseEntity.status(403).body(Map.of("message","Voter not found"));
        if(request.candidateId()==null || em.find(Candidate.class,request.candidateId(),LockModeType.PESSIMISTIC_READ)==null)
            return ResponseEntity.badRequest().body(Map.of("message","Invalid candidate"));
        if(voteRepository.existsByVoterId(voterId))
            return ResponseEntity.status(409).body(Map.of("message","You have already voted"));
        Vote vote=new Vote(); vote.setVoterId(voterId); vote.setCandidateId(request.candidateId());
        voteRepository.saveAndFlush(vote);
        return ResponseEntity.ok(Map.of("message","Vote cast successfully"));
    }
    @GetMapping("/count")
    public Long getCount() { return voteRepository.count(); }
}