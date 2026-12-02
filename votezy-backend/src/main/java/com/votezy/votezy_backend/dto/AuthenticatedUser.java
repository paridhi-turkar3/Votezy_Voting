package com.votezy.votezy_backend.dto;

public record AuthenticatedUser(
        Long id,
        String username,
        String role,
        Long profileId
) {}