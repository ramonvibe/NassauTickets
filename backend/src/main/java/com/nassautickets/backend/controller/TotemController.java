package com.nassautickets.backend.controller;

import com.nassautickets.backend.dto.SenhaResponse;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.service.SenhaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.locks.ReentrantLock;

@RestController
@RequestMapping("/api/totem")
public class TotemController {

    public record EmitirRequest(TipoTicket tipo) {}

    private final SenhaService senhaService;
    private final ReentrantLock lockEmissao = new ReentrantLock();

    public TotemController(SenhaService senhaService) {
        this.senhaService = senhaService;
    }

    @PostMapping("/senhas")
    @ResponseStatus(HttpStatus.CREATED)
    public SenhaResponse emitir(@RequestBody EmitirRequest req) {
        if (req == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o tipo da senha (SP, SG ou SE)");
        // Lock fora da transação: o commit termina antes do unlock, então a próxima emissão já conta esta senha.
        lockEmissao.lock();
        try {
            return senhaService.emitir(req.tipo());
        } finally {
            lockEmissao.unlock();
        }
    }
}
