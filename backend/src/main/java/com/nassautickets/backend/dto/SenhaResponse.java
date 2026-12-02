package com.nassautickets.backend.dto;

import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import java.time.LocalDateTime;

public record SenhaResponse(String numeroSenha, TipoTicket tipo, StatusTicket estado, LocalDateTime dataHoraEmissao) {
    public static SenhaResponse de(Senha s) {
        return new SenhaResponse(s.getNumeroSenha(), s.getTipo(), s.getEstado(), s.getDataHoraEmissao());
    }
}
