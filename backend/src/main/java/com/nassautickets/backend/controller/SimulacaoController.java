package com.nassautickets.backend.controller;

import com.nassautickets.backend.service.SimulacaoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/simulacao")
public class SimulacaoController {
    private final SimulacaoService service;

    public SimulacaoController(SimulacaoService service) {
        this.service = service;
    }

    @PostMapping
    public Map<String, Integer> simular(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                        @RequestParam(defaultValue = "120") int quantidade) {
        return Map.of("geradas", service.simular(data, quantidade));
    }
}
