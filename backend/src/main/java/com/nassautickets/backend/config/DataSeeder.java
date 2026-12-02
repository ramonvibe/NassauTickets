package com.nassautickets.backend.config;

import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.entity.Guiche;
import com.nassautickets.backend.repository.AtendenteRepository;
import com.nassautickets.backend.repository.GuicheRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final AtendenteRepository atendentes;
    private final GuicheRepository guiches;
    private final BCryptPasswordEncoder encoder;

    public DataSeeder(AtendenteRepository atendentes, GuicheRepository guiches, BCryptPasswordEncoder encoder) {
        this.atendentes = atendentes;
        this.guiches = guiches;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (atendentes.count() == 0) {
            atendentes.save(novoAtendente("gestor", "Gestor", "GESTOR", "gestor123"));
            atendentes.save(novoAtendente("atendente", "Atendente 1", "ATENDENTE", "atendente123"));
        }
        if (guiches.count() == 0) {
            for (int i = 1; i <= 3; i++) {
                Guiche g = new Guiche();
                g.setNumeroGuiche(i);
                g.setDescricao("Guichê " + i);
                guiches.save(g);
            }
        }
    }

    private Atendente novoAtendente(String login, String nome, String perfil, String senha) {
        Atendente a = new Atendente();
        a.setLogin(login);
        a.setNome(nome);
        a.setPerfil(perfil);
        a.setSenhaAcesso(encoder.encode(senha));
        return a;
    }
}
