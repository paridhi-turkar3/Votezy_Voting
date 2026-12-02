package com.votezy.votezy_backend.dto;

public record LoginResponse(
        String token,
        String role,
        String username,
        Long profileId,
        long expiresIn
) {}
