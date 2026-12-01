package com.nassautickets.backend.dto;
import java.time.LocalDateTime;
public record ChamadaRequest(LocalDateTime dataHora, Integer numeroChamada, String numeroSenha, Integer numeroGuiche, String login) {}
