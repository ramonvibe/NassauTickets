package com.nassautickets.backend.controller;

import com.nassautickets.backend.entity.Chamada;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.ChamadaRepository;
import com.nassautickets.backend.repository.SenhaRepository;
import com.nassautickets.backend.service.ExpedienteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;

/** Endpoints públicos do painel, da fila e do expediente. */
@RestController
@RequestMapping("/api")
public class PainelController {

    public record PainelItem(Integer idChamada, String numeroSenha, TipoTicket tipo, Integer numeroGuiche,
                             Integer numeroChamada, LocalDateTime dataHora) {}

    public record ExpedienteResponse(boolean aberto, String inicio, String fim) {}

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ChamadaRepository chamadas;
    private final SenhaRepository senhas;
    private final ExpedienteService expediente;

    public PainelController(ChamadaRepository chamadas, SenhaRepository senhas, ExpedienteService expediente) {
        this.chamadas = chamadas;
        this.senhas = senhas;
        this.expediente = expediente;
    }

    @GetMapping("/painel")
    public List<PainelItem> painel() {
        // Uma linha por senha: a segunda chamada substitui a primeira no painel.
        Set<String> vistas = new HashSet<>();
        return chamadas.findTop20ByOrderByDataHoraDescIdChamadaDesc().stream()
                .filter(c -> vistas.add(c.getSenha().getNumeroSenha()))
                .limit(5)
                .map(PainelController::item)
                .toList();
    }

    @GetMapping("/fila/resumo")
    public Map<String, Long> resumoFila() {
        LocalDateTime hoje = LocalDate.now().atStartOfDay();
        Map<String, Long> r = new LinkedHashMap<>();
        long total = 0;
        for (TipoTicket tipo : TipoTicket.values()) {
            long n = senhas.countByEstadoAndTipoAndDataHoraEmissaoGreaterThanEqual(StatusTicket.AGUARDANDO, tipo, hoje);
            r.put(tipo.name(), n);
            total += n;
        }
        r.put("total", total);
        return r;
    }

    @GetMapping("/expediente")
    public ExpedienteResponse expediente() {
        return new ExpedienteResponse(expediente.aberto(), expediente.getInicio().format(HORA), expediente.getFim().format(HORA));
    }

    private static PainelItem item(Chamada c) {
        return new PainelItem(c.getIdChamada(), c.getSenha().getNumeroSenha(), c.getSenha().getTipo(),
                c.getGuiche().getNumeroGuiche(), c.getNumeroChamada(), c.getDataHora());
    }
}
