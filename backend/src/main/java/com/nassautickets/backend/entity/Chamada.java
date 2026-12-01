package com.nassautickets.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chamada")
public class Chamada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chamada")
    private Integer idChamada;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    @Column(name = "numero_chamada", nullable = false)
    private Integer numeroChamada;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_senha", referencedColumnName = "numero_senha", nullable = false)
    private Senha senha;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_guiche", referencedColumnName = "numero_guiche", nullable = false)
    private Guiche guiche;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "login", referencedColumnName = "login", nullable = false)
    private Atendente atendente;
    @JsonIgnore
    @OneToMany(mappedBy = "chamada")
    private List<Atendimento> atendimentos = new ArrayList<>();
    public Chamada() {}
    public Integer getIdChamada() { return idChamada; }
    public void setIdChamada(Integer idChamada) { this.idChamada = idChamada; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public Integer getNumeroChamada() { return numeroChamada; }
    public void setNumeroChamada(Integer numeroChamada) { this.numeroChamada = numeroChamada; }
    public Senha getSenha() { return senha; }
    public void setSenha(Senha senha) { this.senha = senha; }
    public Guiche getGuiche() { return guiche; }
    public void setGuiche(Guiche guiche) { this.guiche = guiche; }
    public Atendente getAtendente() { return atendente; }
    public void setAtendente(Atendente atendente) { this.atendente = atendente; }
    public List<Atendimento> getAtendimentos() { return atendimentos; }
}
