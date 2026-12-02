package com.nassautickets.backend.dto;
import java.time.LocalDateTime;
public record AtendimentoRequest(LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, Integer idChamada) {}
