package com.nassautickets.backend.dto;

public record LoginRequest(
        String login,
        Integer senhaAcesso
) {}