package com.nassautickets.backend.service;

import com.nassautickets.backend.dto.RelatorioResponse;
import com.nassautickets.backend.dto.RelatorioResponse.Auditoria;
import com.nassautickets.backend.dto.RelatorioResponse.Detalhe;
import com.nassautickets.backend.dto.RelatorioResponse.PorAtendente;
import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.entity.Atendimento;
import com.nassautickets.backend.entity.Chamada;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.AtendimentoRepository;
import com.nassautickets.backend.repository.ChamadaRepository;
import com.nassautickets.backend.repository.SenhaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class RelatorioService {
    private final SenhaRepository senhas;
    private final ChamadaRepository chamadas;
    private final AtendimentoRepository atendimentos;

    public RelatorioService(SenhaRepository senhas, ChamadaRepository chamadas, AtendimentoRepository atendimentos) {
        this.senhas = senhas;
        this.chamadas = chamadas;
        this.atendimentos = atendimentos;
    }

    /** Intervalo [inicio, fim] em dias, filtrado pela data de emissão da senha. */
    @Transactional(readOnly = true)
    public RelatorioResponse gerar(String periodo, LocalDate inicio, LocalDate fim) {
        LocalDateTime de = inicio.atStartOfDay();
        LocalDateTime ate = fim.plusDays(1).atStartOfDay();
        List<Senha> listaSenhas = senhas.findByDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThanOrderByDataHoraEmissaoAscNumeroSenhaAsc(de, ate);
        List<Chamada> listaChamadas = chamadas.doPeriodo(de, ate);
        List<Atendimento> listaAtendimentos = atendimentos.doPeriodo(de, ate);

        Map<String, Long> emitidasPorTipo = contadorPorTipo();
        Map<String, Long> atendidasPorTipo = contadorPorTipo();
        long atendidas = 0;
        for (Senha s : listaSenhas) {
            emitidasPorTipo.merge(s.getTipo().name(), 1L, Long::sum);
            if (s.getEstado() == StatusTicket.ATENDIDA) {
                atendidasPorTipo.merge(s.getTipo().name(), 1L, Long::sum);
                atendidas++;
            }
        }

        // Atendimento por senha (o último, se houver mais de um) e somente os finalizados para tempos médios.
        Map<String, Atendimento> atendimentoPorSenha = new HashMap<>();
        Map<String, List<Double>> duracoesPorTipo = new HashMap<>();
        Map<String, List<Double>> duracoesPorLogin = new TreeMap<>();
        Map<String, Atendente> atendentePorLogin = new HashMap<>();
        List<Double> todas = new ArrayList<>();
        for (Atendimento a : listaAtendimentos) {
            Chamada c = a.getChamada();
            atendimentoPorSenha.put(c.getSenha().getNumeroSenha(), a);
            if (a.getDataHoraFim() == null) continue;
            double minutos = Duration.between(a.getDataHoraInicio(), a.getDataHoraFim()).toSeconds() / 60.0;
            todas.add(minutos);
            duracoesPorTipo.computeIfAbsent(c.getSenha().getTipo().name(), k -> new ArrayList<>()).add(minutos);
            duracoesPorLogin.computeIfAbsent(c.getAtendente().getLogin(), k -> new ArrayList<>()).add(minutos);
            atendentePorLogin.put(c.getAtendente().getLogin(), c.getAtendente());
        }

        Map<String, Double> tempoMedio = new LinkedHashMap<>();
        for (TipoTicket t : TipoTicket.values()) tempoMedio.put(t.name(), media(duracoesPorTipo.get(t.name())));
        tempoMedio.put("geral", media(todas));

        List<PorAtendente> porAtendente = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : duracoesPorLogin.entrySet()) {
            porAtendente.add(new PorAtendente(e.getKey(), atendentePorLogin.get(e.getKey()).getNome(),
                    e.getValue().size(), media(e.getValue())));
        }

        List<Detalhe> detalhado = new ArrayList<>();
        for (Senha s : listaSenhas) {
            Atendimento a = atendimentoPorSenha.get(s.getNumeroSenha());
            detalhado.add(new Detalhe(s.getNumeroSenha(), s.getTipo(), s.getEstado(), s.getDataHoraEmissao(),
                    a == null ? null : a.getDataHoraInicio(),
                    a == null ? null : a.getChamada().getGuiche().getNumeroGuiche()));
        }

        // Uma linha por senha chamada, na ordem da primeira chamada.
        Map<String, Chamada> primeiras = new LinkedHashMap<>();
        Map<String, Chamada> segundas = new HashMap<>();
        for (Chamada c : listaChamadas) {
            String numero = c.getSenha().getNumeroSenha();
            if (c.getNumeroChamada() == 1) primeiras.putIfAbsent(numero, c);
            else segundas.put(numero, c);
        }
        List<Auditoria> auditoria = new ArrayList<>();
        for (Chamada p : primeiras.values()) {
            String numero = p.getSenha().getNumeroSenha();
            Chamada seg = segundas.get(numero);
            Atendimento a = atendimentoPorSenha.get(numero);
            auditoria.add(new Auditoria(p.getAtendente().getLogin(), p.getGuiche().getNumeroGuiche(), numero,
                    p.getDataHora(), seg == null ? null : seg.getDataHora(),
                    a == null ? null : a.getDataHoraInicio(), a == null ? null : a.getDataHoraFim()));
        }

        return new RelatorioResponse(periodo, inicio, fim, listaSenhas.size(), atendidas, emitidasPorTipo,
                atendidasPorTipo, tempoMedio, porAtendente, detalhado, auditoria);
    }

    private static Map<String, Long> contadorPorTipo() {
        Map<String, Long> m = new LinkedHashMap<>();
        for (TipoTicket t : TipoTicket.values()) m.put(t.name(), 0L);
        return m;
    }

    private static double media(List<Double> valores) {
        if (valores == null || valores.isEmpty()) return 0.0;
        double soma = 0;
        for (double v : valores) soma += v;
        return Math.round(soma / valores.size() * 10) / 10.0;
    }
}
