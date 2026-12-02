package com.nassautickets.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guiche")
public class Guiche {
    @Id
    @Column(name = "numero_guiche", nullable = false)
    private Integer numeroGuiche;
    @Column(name = "descricao", length = 30, nullable = false)
    private String descricao;
    @JsonIgnore
    @OneToMany(mappedBy = "guiche")
    private List<Chamada> chamadas = new ArrayList<>();
    public Guiche() {}
    public Integer getNumeroGuiche() { return numeroGuiche; }
    public void setNumeroGuiche(Integer numeroGuiche) { this.numeroGuiche = numeroGuiche; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public List<Chamada> getChamadas() { return chamadas; }
}
