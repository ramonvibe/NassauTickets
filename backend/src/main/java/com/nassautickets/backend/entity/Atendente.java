package com.nassautickets.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "atendente")
public class Atendente {
    @Id
    @Column(name = "login", length = 45, nullable = false)
    private String login;
    @Column(name = "perfil", length = 45, nullable = false)
    private String perfil;
    @Column(name = "nome", length = 45, nullable = false)
    private String nome;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "senha_acesso", nullable = false)
    private Integer senhaAcesso;
    @JsonIgnore
    @OneToMany(mappedBy = "atendente")
    private List<Chamada> chamadas = new ArrayList<>();
    public Atendente() {}
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getSenhaAcesso() { return senhaAcesso; }
    public void setSenhaAcesso(Integer senhaAcesso) { this.senhaAcesso = senhaAcesso; }
    public List<Chamada> getChamadas() { return chamadas; }
}
