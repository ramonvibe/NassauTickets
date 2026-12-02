package com.nassautickets.backend.service;

import com.nassautickets.backend.entity.*;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Gera um dia de dados coerentes para relatórios (não simula a fila em tempo real). */
@Service
public class SimulacaoService {
    private final SenhaRepository senhas;
    private final ChamadaRepository chamadas;
    private final AtendimentoRepository atendimentos;
    private final AtendenteRepository atendentes;
    private final GuicheRepository guiches;
    private final ExpedienteService expediente;
    private final Random random = new Random();

    public SimulacaoService(SenhaRepository senhas, ChamadaRepository chamadas, AtendimentoRepository atendimentos,
                            AtendenteRepository atendentes, GuicheRepository guiches, ExpedienteService expediente) {
        this.senhas = senhas;
        this.chamadas = chamadas;
        this.atendimentos = atendimentos;
        this.atendentes = atendentes;
        this.guiches = guiches;
        this.expediente = expediente;
    }

    @Transactional
    public int simular(LocalDate data, int quantidade) {
        if (quantidade < 1 || quantidade > 2000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade deve estar entre 1 e 2000");
        if (senhas.existsByDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThan(data.atStartOfDay(), data.plusDays(1).atStartOfDay())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existem senhas nessa data");
        }
        List<Guiche> listaGuiches = guiches.findAll();
        List<Atendente> listaAtendentes = atendentes.findAll();
        if (listaGuiches.isEmpty() || listaAtendentes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cadastre ao menos um guichê e um atendente antes de simular");
        }

        // Horários de emissão aleatórios dentro do expediente, em ordem, para a sequência por tipo seguir o tempo.
        int inicioSeg = expediente.getInicio().toSecondOfDay();
        int duracaoSeg = expediente.getFim().toSecondOfDay() - inicioSeg;
        List<Integer> segundos = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) segundos.add(inicioSeg + random.nextInt(duracaoSeg));
        Collections.sort(segundos);

        Map<TipoTicket, Integer> sequencia = new EnumMap<>(TipoTicket.class);
        for (int i = 0; i < quantidade; i++) {
            TipoTicket tipo = sortearTipo();
            int seq = sequencia.merge(tipo, 1, Integer::sum);
            LocalDateTime emissao = data.atStartOfDay().plusSeconds(segundos.get(i));

            Senha s = new Senha();
            s.setNumeroSenha(SenhaService.numero(data, tipo, seq));
            s.setTipo(tipo);
            s.setDataHoraEmissao(emissao);
            boolean faltou = random.nextDouble() < 0.05;
            s.setEstado(faltou ? StatusTicket.NAO_COMPARECEU : StatusTicket.ATENDIDA);
            s = senhas.save(s);

            Guiche guiche = listaGuiches.get(i % listaGuiches.size());
            Atendente atendente = listaAtendentes.get(i % listaAtendentes.size());
            LocalDateTime primeira = emissao.plusSeconds(60 + random.nextInt(14 * 60)); // espera de 1 a 15 min
            Chamada c1 = chamadas.save(chamada(s, guiche, atendente, 1, primeira));

            if (faltou) {
                chamadas.save(chamada(s, guiche, atendente, 2, primeira.plusSeconds(60 + random.nextInt(60))));
                continue;
            }
            Atendimento a = new Atendimento();
            a.setChamada(c1);
            a.setDataHoraInicio(primeira.plusSeconds(10 + random.nextInt(50)));
            a.setDataHoraFim(a.getDataHoraInicio().plusSeconds(duracaoSegundos(tipo)));
            atendimentos.save(a);
        }
        return quantidade;
    }

    private TipoTicket sortearTipo() {
        double r = random.nextDouble();
        if (r < 0.20) return TipoTicket.SP;
        if (r < 0.70) return TipoTicket.SG;
        return TipoTicket.SE;
    }

    /** SG: 5 min ±3 (uniforme); SP: 15 min ±5 (uniforme); SE: 1 min em 95% dos casos, 5 min em 5%. */
    private long duracaoSegundos(TipoTicket tipo) {
        return switch (tipo) {
            case SG -> Math.round((2 + random.nextDouble() * 6) * 60);
            case SP -> Math.round((10 + random.nextDouble() * 10) * 60);
            case SE -> random.nextDouble() < 0.95 ? 60 : 5 * 60;
        };
    }

    private static Chamada chamada(Senha s, Guiche g, Atendente a, int numero, LocalDateTime quando) {
        Chamada c = new Chamada();
        c.setSenha(s);
        c.setGuiche(g);
        c.setAtendente(a);
        c.setNumeroChamada(numero);
        c.setDataHora(quando);
        return c;
    }
}
