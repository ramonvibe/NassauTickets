package com.nassautickets.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "atendimento")
public class Atendimento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_atendimento")
    private Integer idAtendimento;
    @Column(name = "data_hora_inicio", nullable = false)
    private LocalDateTime dataHoraInicio;
    @Column(name = "data_hora_fim")
    private LocalDateTime dataHoraFim;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_chamada", referencedColumnName = "id_chamada", nullable = false)
    private Chamada chamada;
    public Atendimento() {}
    public Integer getIdAtendimento() { return idAtendimento; }
    public void setIdAtendimento(Integer idAtendimento) { this.idAtendimento = idAtendimento; }
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime dataHoraInicio) { this.dataHoraInicio = dataHoraInicio; }
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime dataHoraFim) { this.dataHoraFim = dataHoraFim; }
    public Chamada getChamada() { return chamada; }
    public void setChamada(Chamada chamada) { this.chamada = chamada; }
}
