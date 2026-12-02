package com.nassautickets.backend.config;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// shortcut: tokens em memória somem ao reiniciar; trocar por JWT/sessão persistida se houver mais de uma instância
@Component
public class TokenStore {
    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public String criar(String login) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, login);
        return token;
    }

    public String login(String token) {
        return token == null ? null : tokens.get(token);
    }

    public void remover(String token) {
        if (token != null) tokens.remove(token);
    }

    public static String extrair(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) return null;
        return authorization.substring(7).trim();
    }
}
