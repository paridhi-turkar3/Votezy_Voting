package com.votezy.votezy_backend.controller;

import com.votezy.votezy_backend.dto.AuthenticatedUser;
import com.votezy.votezy_backend.dto.LoginRequest;
import com.votezy.votezy_backend.dto.LoginResponse;
import com.votezy.votezy_backend.service.AuthService;
import com.votezy.votezy_backend.service.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JwtService jwtService) {

        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        try {

            AuthenticatedUser user =
                    authService.authenticate(request);

            String token =
                    jwtService.generateToken(user);

            LoginResponse response =
                    new LoginResponse(
                            token,
                            user.role(),
                            user.username(),
                            user.profileId(),
                            1800
                    );

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (BadCredentialsException ex) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                        "message",
                        "Invalid credentials or account not approved"
                    ));
        }
    }
}
