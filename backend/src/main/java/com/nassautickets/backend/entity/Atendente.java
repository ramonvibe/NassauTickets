package com.nassautickets.backend.entity;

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
    // hash BCrypt; nunca sai em respostas (controllers usam DTOs)
    @Column(name = "senha_acesso", length = 100, nullable = false)
    private String senhaAcesso;
    @OneToMany(mappedBy = "atendente")
    private List<Chamada> chamadas = new ArrayList<>();
    public Atendente() {}
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getSenhaAcesso() { return senhaAcesso; }
    public void setSenhaAcesso(String senhaAcesso) { this.senhaAcesso = senhaAcesso; }
    public List<Chamada> getChamadas() { return chamadas; }
}
