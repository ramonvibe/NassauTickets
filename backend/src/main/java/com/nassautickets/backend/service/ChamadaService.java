
package com.nassautickets.backend.service;

import com.nassautickets.backend.entity.*;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ChamadaService {

    private final ChamadaRepository chamadas;
    private final SenhaRepository senhas;
    private final AtendenteRepository atendentes;
    private final GuicheRepository guiches;

    public ChamadaService(
            ChamadaRepository chamadas,
            SenhaRepository senhas,
            AtendenteRepository atendentes,
            GuicheRepository guiches
    ) {
        this.chamadas = chamadas;
        this.senhas = senhas;
        this.atendentes = atendentes;
        this.guiches = guiches;
    }

    @Transactional
    public Chamada chamarProxima(String login, Integer numeroGuiche) {

        LocalTime agora = LocalTime.now();

        if (agora.isBefore(LocalTime.of(7, 0))
                || !agora.isBefore(LocalTime.of(17, 0))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O horário de chamadas é das 7h às 17h."
            );
        }

        Atendente atendente = atendentes.findById(login)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Atendente não encontrado."
                ));

        Guiche guiche = guiches.findById(numeroGuiche)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Guichê não encontrado."
                ));

        List<Senha> fila = senhas.buscarSenhasParaChamada(
                StatusTicket.AGUARDANDO
        );

        if (fila.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Não existem senhas aguardando."
            );
        }

        Senha escolhida = escolherProxima(fila);

        Integer ultimaChamada =
                chamadas.buscarUltimoNumeroChamada(escolhida.getNumeroSenha());

        Chamada chamada = new Chamada();
        chamada.setDataHora(LocalDateTime.now());
        chamada.setNumeroChamada(ultimaChamada + 1);
        chamada.setSenha(escolhida);
        chamada.setAtendente(atendente);
        chamada.setGuiche(guiche);

        escolhida.setEstado(StatusTicket.CHAMADO);
        senhas.save(escolhida);

        return chamadas.save(chamada);
    }

    private Senha escolherProxima(List<Senha> fila) {

        List<Senha> prioritarias = fila.stream()
                .filter(s -> s.getTipo() == TipoTicket.SPRIORITARIA)
                .toList();

        List<Senha> exames = fila.stream()
                .filter(s -> s.getTipo() == TipoTicket.SEXAMES)
                .toList();

        List<Senha> gerais = fila.stream()
                .filter(s -> s.getTipo() == TipoTicket.SGERAL)
                .toList();

        Chamada ultima = chamadas
                .findTopByOrderByDataHoraDescIdChamadaDesc()
                .orElse(null);

        // Alternância entre prioritária e não prioritária.
        boolean ultimaFoiPrioritaria = ultima != null
                && ultima.getSenha().getTipo() == TipoTicket.SPRIORITARIA;

        if (!prioritarias.isEmpty() && !ultimaFoiPrioritaria) {
            return prioritarias.get(0);
        }

        if (!exames.isEmpty()) {
            return exames.get(0);
        }

        if (!gerais.isEmpty()) {
            return gerais.get(0);
        }

        if (!prioritarias.isEmpty()) {
            return prioritarias.get(0);
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Não existem senhas disponíveis."
        );
    }
}
