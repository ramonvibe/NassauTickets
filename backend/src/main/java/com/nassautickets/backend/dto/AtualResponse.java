package com.nassautickets.backend.dto;

import com.nassautickets.backend.entity.Chamada;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import java.time.LocalDateTime;

public record AtualResponse(String numeroSenha, TipoTicket tipo, StatusTicket estado, Integer numeroGuiche,
                            Integer numeroChamada, LocalDateTime dataHoraEmissao, LocalDateTime dataHoraChamada) {
    public static AtualResponse de(Chamada c) {
        Senha s = c.getSenha();
        return new AtualResponse(s.getNumeroSenha(), s.getTipo(), s.getEstado(), c.getGuiche().getNumeroGuiche(),
                c.getNumeroChamada(), s.getDataHoraEmissao(), c.getDataHora());
    }
}
