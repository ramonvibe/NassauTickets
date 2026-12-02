package com.nassautickets.backend.service;

import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.repository.SenhaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class ExpedienteService {
    private final SenhaRepository senhas;
    private final LocalTime inicio;
    private final LocalTime fim;
    private volatile LocalDate ultimaLimpeza;

    public ExpedienteService(SenhaRepository senhas,
                             @Value("${nassau.expediente.inicio}") String inicio,
                             @Value("${nassau.expediente.fim}") String fim) {
        this.senhas = senhas;
        this.inicio = LocalTime.parse(inicio);
        this.fim = LocalTime.parse(fim);
    }

    public LocalTime getInicio() { return inicio; }
    public LocalTime getFim() { return fim; }

    public boolean aberto() {
        LocalTime agora = LocalTime.now();
        return !agora.isBefore(inicio) && agora.isBefore(fim);
    }

    // Roda a cada minuto e lê o fim da config: depois do fim do expediente descarta as AGUARDANDO
    // (também cobre o caso de a aplicação estar parada exatamente no horário de fechamento).
    @Scheduled(cron = "0 * * * * *")
    public void fecharExpediente() {
        if (!LocalTime.now().isBefore(fim)) {
            senhas.mudarEstadoEmitidasAntes(StatusTicket.AGUARDANDO, StatusTicket.DESCARTADA, LocalDateTime.now());
        }
    }

    // Chamado na emissão e na chamada: na primeira vez do dia descarta sobras AGUARDANDO de dias anteriores.
    public void descartarSobrasDeDiasAnteriores() {
        LocalDate hoje = LocalDate.now();
        if (hoje.equals(ultimaLimpeza)) return;
        senhas.mudarEstadoEmitidasAntes(StatusTicket.AGUARDANDO, StatusTicket.DESCARTADA, hoje.atStartOfDay());
        ultimaLimpeza = hoje;
    }
}
