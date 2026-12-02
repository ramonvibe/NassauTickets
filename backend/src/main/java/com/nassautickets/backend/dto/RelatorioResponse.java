package com.nassautickets.backend.dto;

import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record RelatorioResponse(
        String periodo,
        LocalDate inicio,
        LocalDate fim,
        long emitidas,
        long atendidas,
        Map<String, Long> emitidasPorTipo,
        Map<String, Long> atendidasPorTipo,
        Map<String, Double> tempoMedioMinutos,
        List<PorAtendente> porAtendente,
        List<Detalhe> detalhado,
        List<Auditoria> auditoria) {

    public record PorAtendente(String login, String nome, long atendidas, double tempoMedioMinutos) {}

    public record Detalhe(String numeroSenha, TipoTicket tipo, StatusTicket estado, LocalDateTime dataHoraEmissao,
                          LocalDateTime dataHoraAtendimento, Integer numeroGuiche) {}

    public record Auditoria(String atendente, Integer numeroGuiche, String numeroSenha, LocalDateTime primeiraChamada,
                            LocalDateTime segundaChamada, LocalDateTime inicioAtendimento, LocalDateTime fimAtendimento) {}
}
