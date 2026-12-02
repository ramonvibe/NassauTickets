package com.nassautickets.backend.config;

import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.repository.AtendenteRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    // Nome do atributo do request com o login do usuário autenticado.
    public static final String LOGIN = "login";

    private final TokenStore tokens;
    private final AtendenteRepository atendentes;

    public AuthInterceptor(TokenStore tokens, AtendenteRepository atendentes) {
        this.tokens = tokens;
        this.atendentes = atendentes;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if ("OPTIONS".equals(request.getMethod()) || publica(path)) return true;

        String login = tokens.login(TokenStore.extrair(request.getHeader("Authorization")));
        if (login == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login para continuar");
        Atendente atendente = atendentes.findById(login).orElse(null);
        if (atendente == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado");
        request.setAttribute(LOGIN, login);

        if (somenteGestor(path, request.getMethod()) && !"GESTOR".equals(atendente.getPerfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito ao gestor");
        }
        return true;
    }

    private boolean publica(String path) {
        return path.equals("/api/auth/login")
                || path.startsWith("/api/totem/")
                || path.equals("/api/painel")
                || path.startsWith("/api/fila/")
                || path.equals("/api/expediente")
                || path.equals("/api/health");
    }

    private boolean somenteGestor(String path, String metodo) {
        if (path.equals("/api/guiches") || path.startsWith("/api/guiches/")) return !"GET".equals(metodo);
        return path.equals("/api/atendentes") || path.startsWith("/api/atendentes/")
                || path.equals("/api/relatorios") || path.startsWith("/api/relatorios/")
                || path.equals("/api/simulacao");
    }
}
