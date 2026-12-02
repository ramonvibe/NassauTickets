package com.nassautickets.backend.service;

import com.nassautickets.backend.dto.EmissaoSenhaRequest;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.SenhaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class EmissaoSenhaService {

    private final SenhaRepository repo;

    public EmissaoSenhaService(SenhaRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Senha emitir(EmissaoSenhaRequest request) {

        if (request == null || request.tipo() == null) {
            throw new IllegalArgumentException("Tipo de senha obrigatório.");
        }

        TipoTicket tipo = request.tipo();

        String prefixo = switch (tipo) {
            case SPRIORITARIA -> "SP";
            case SGERAL -> "SG";
            case SEXAMES -> "SE";
        };

        LocalDate hoje = LocalDate.now();

        repo.incrementarSequencia(hoje, prefixo);

        Integer sequencia = repo.buscarSequencia(hoje, prefixo);

        String numeroSenha = String.format(
                "%02d%02d%02d-%s%03d",
                hoje.getYear() % 100,
                hoje.getMonthValue(),
                hoje.getDayOfMonth(),
                prefixo,
                sequencia
        );

        Senha senha = new Senha();

        senha.setNumeroSenha(numeroSenha);
        senha.setTipo(tipo);
        senha.setEstado(StatusTicket.AGUARDANDO);
        senha.setDataHoraEmissao(LocalDateTime.now());

        return repo.save(senha);
    }
}