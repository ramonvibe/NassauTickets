package com.nassautickets.backend.service;

import com.nassautickets.backend.enums.TipoTicket;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrioridadeTest {

    @Test
    void semChamadaNoDiaComecaPorSP() {
        assertEquals(List.of(TipoTicket.SP, TipoTicket.SE, TipoTicket.SG), AtendimentoService.ordemPrioridade(null));
    }

    @Test
    void depoisDeSPVemSEDepoisSG() {
        assertEquals(List.of(TipoTicket.SE, TipoTicket.SG, TipoTicket.SP), AtendimentoService.ordemPrioridade(TipoTicket.SP));
    }

    @Test
    void depoisDeSEouSGVoltaParaSP() {
        assertEquals(List.of(TipoTicket.SP, TipoTicket.SE, TipoTicket.SG), AtendimentoService.ordemPrioridade(TipoTicket.SE));
        assertEquals(List.of(TipoTicket.SP, TipoTicket.SE, TipoTicket.SG), AtendimentoService.ordemPrioridade(TipoTicket.SG));
    }

    @Test
    void numeracaoSegueFormatoYYMMDDPPSQ() {
        assertEquals("261202-SP001", SenhaService.numero(LocalDate.of(2026, 12, 2), TipoTicket.SP, 1));
        assertEquals("261202-SE042", SenhaService.numero(LocalDate.of(2026, 12, 2), TipoTicket.SE, 42));
    }
}
