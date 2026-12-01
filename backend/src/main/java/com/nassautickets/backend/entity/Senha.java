package com.nassautickets.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "senha")
public class Senha {
    @Id
    @Column(name = "numero_senha", length = 30, nullable = false)
    private String numeroSenha;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private StatusTicket estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 20, nullable = false)
    private TipoTicket tipo;

    @Column(name = "data_hora_emissao", nullable = false)
    private LocalDateTime dataHoraEmissao;

    @JsonIgnore
    @OneToMany(mappedBy = "senha")
    private List<Chamada> chamadas = new ArrayList<>();

    public Senha() {}
    public String getNumeroSenha() { return numeroSenha; }
    public void setNumeroSenha(String numeroSenha) { this.numeroSenha = numeroSenha; }
    public StatusTicket getEstado() { return estado; }
    public void setEstado(StatusTicket estado) { this.estado = estado; }
    public TipoTicket getTipo() { return tipo; }
    public void setTipo(TipoTicket tipo) { this.tipo = tipo; }
    public LocalDateTime getDataHoraEmissao() { return dataHoraEmissao; }
    public void setDataHoraEmissao(LocalDateTime dataHoraEmissao) { this.dataHoraEmissao = dataHoraEmissao; }
    public List<Chamada> getChamadas() { return chamadas; }
}
