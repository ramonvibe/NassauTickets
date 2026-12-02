package com.nassautickets.backend.controller;

import com.nassautickets.backend.config.AuthInterceptor;
import com.nassautickets.backend.dto.AtualResponse;
import com.nassautickets.backend.service.AtendimentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/atendimento")
public class AtendimentoController {

    public record ChamarProximaRequest(Integer numeroGuiche) {}

    private final AtendimentoService service;

    public AtendimentoController(AtendimentoService service) {
        this.service = service;
    }

    @GetMapping("/atual")
    public ResponseEntity<AtualResponse> atual(@RequestAttribute(AuthInterceptor.LOGIN) String login) {
        return okOuVazio(service.atual(login));
    }

    @PostMapping("/chamar-proxima")
    public ResponseEntity<AtualResponse> chamarProxima(@RequestAttribute(AuthInterceptor.LOGIN) String login,
                                                       @RequestBody ChamarProximaRequest req) {
        return okOuVazio(service.chamarProxima(login, req == null ? null : req.numeroGuiche()));
    }

    @PostMapping("/chamar-novamente")
    public AtualResponse chamarNovamente(@RequestAttribute(AuthInterceptor.LOGIN) String login) {
        return service.chamarNovamente(login);
    }

    @PostMapping("/iniciar")
    public AtualResponse iniciar(@RequestAttribute(AuthInterceptor.LOGIN) String login) {
        return service.iniciar(login);
    }

    @PostMapping("/finalizar")
    public AtualResponse finalizar(@RequestAttribute(AuthInterceptor.LOGIN) String login) {
        return service.finalizar(login);
    }

    private static ResponseEntity<AtualResponse> okOuVazio(AtualResponse r) {
        return r == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(r);
    }
}
