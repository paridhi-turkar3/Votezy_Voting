
package com.votezy.votezy_backend.service;

import com.votezy.votezy_backend.dto.AuthenticatedUser;
import com.votezy.votezy_backend.dto.LoginRequest;
import com.votezy.votezy_backend.entity.Admin;
import com.votezy.votezy_backend.entity.UserAccount;
import com.votezy.votezy_backend.repository.AdminRepository;
import com.votezy.votezy_backend.repository.UserAccountRepository;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AdminRepository adminRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Temporary compatibility with the existing admin controller
    @Transactional
    public boolean login(LoginRequest request) {

        if (request == null ||
                !"ADMIN".equalsIgnoreCase(request.getRole())) {
            return false;
        }

        try {
            authenticate(request);
            return true;
        } catch (BadCredentialsException ex) {
            return false;
        }
    }

    // Role-based authentication
    @Transactional
    public AuthenticatedUser authenticate(LoginRequest request) {

        if (request == null ||
                request.getPassword() == null ||
                request.getPassword().isBlank() ||
                request.getRole() == null ||
                request.getPassword()
                        .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw invalidCredentials();
        }

        String role = request.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        return switch (role) {
            case "ADMIN" -> authenticateAdmin(request);

            case "VOTER", "CANDIDATE" ->
                    authenticateAccount(request, role);

            default -> throw invalidCredentials();
        };
    }

    // Admin authentication
    private AuthenticatedUser authenticateAdmin(
            LoginRequest request) {

        if (request.getUsername() == null ||
                request.getUsername().isBlank()) {
            throw invalidCredentials();
        }

        Admin admin = adminRepository
                .findByUsername(request.getUsername().trim())
                .orElseThrow(this::invalidCredentials);

        String storedPassword = admin.getPassword();

        if (storedPassword == null) {
            throw invalidCredentials();
        }

        // Existing BCrypt password
        if (storedPassword.startsWith("$2")) {

            if (!passwordEncoder.matches(
                    request.getPassword(), storedPassword)) {

                throw invalidCredentials();
            }

        } else {

            // Temporary migration of existing plaintext password
            boolean valid = MessageDigest.isEqual(
                    storedPassword.getBytes(StandardCharsets.UTF_8),
                    request.getPassword()
                            .getBytes(StandardCharsets.UTF_8)
            );

            if (!valid) {
                throw invalidCredentials();
            }

            admin.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );

            adminRepository.save(admin);
        }

        return new AuthenticatedUser(
                admin.getId(),
                admin.getUsername(),
                "ADMIN",
                null
        );
    }

    // Voter and candidate authentication
    private AuthenticatedUser authenticateAccount(
            LoginRequest request,
            String role) {

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw invalidCredentials();
        }

        UserAccount account = userAccountRepository
                .findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(this::invalidCredentials);

        if (!account.isActive() ||
                !account.isApproved() ||
                !account.getRole().name().equals(role) ||
                !passwordEncoder.matches(
                        request.getPassword(),
                        account.getPasswordHash())) {

            throw invalidCredentials();
        }

        Long profileId;

        if ("VOTER".equals(role)) {

            if (account.getVoter() == null) {
                throw invalidCredentials();
            }

            profileId = account.getVoter().getId();

        } else {

            if (account.getCandidate() == null) {
                throw invalidCredentials();
            }

            profileId = account.getCandidate().getId();
        }

        return new AuthenticatedUser(
                account.getId(),
                account.getEmail(),
                role,
                profileId
        );
    }

    private BadCredentialsException invalidCredentials() {

        return new BadCredentialsException(
                "Invalid credentials or account not approved"
        );
    }
}
