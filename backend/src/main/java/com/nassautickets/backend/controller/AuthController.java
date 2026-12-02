package com.nassautickets.backend.controller;

import com.nassautickets.backend.config.TokenStore;
import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.repository.AtendenteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(String login, String senha) {}

    public record LoginResponse(String token, String login, String nome, String perfil) {}

    private final AtendenteRepository atendentes;
    private final TokenStore tokens;
    private final BCryptPasswordEncoder encoder;

    public AuthController(AtendenteRepository atendentes, TokenStore tokens, BCryptPasswordEncoder encoder) {
        this.atendentes = atendentes;
        this.tokens = tokens;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        Atendente a = (req == null || req.login() == null) ? null : atendentes.findById(req.login()).orElse(null);
        if (a == null || req.senha() == null || !encoder.matches(req.senha(), a.getSenhaAcesso())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos");
        }
        return new LoginResponse(tokens.criar(a.getLogin()), a.getLogin(), a.getNome(), a.getPerfil());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        tokens.remover(TokenStore.extrair(authorization));
    }
}
