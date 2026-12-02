package com.nassautickets.backend.controller;

import com.nassautickets.backend.dto.RelatorioResponse;
import com.nassautickets.backend.service.RelatorioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {
    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    /** ?periodo=dia&data=2026-12-02 ou ?periodo=mes&mes=2026-12 (sem data/mês usa hoje/mês atual). */
    @GetMapping
    public RelatorioResponse gerar(@RequestParam(defaultValue = "dia") String periodo,
                                   @RequestParam(required = false) String data,
                                   @RequestParam(required = false) String mes) {
        try {
            if ("dia".equals(periodo)) {
                LocalDate dia = data == null || data.isBlank() ? LocalDate.now() : LocalDate.parse(data);
                return service.gerar("dia", dia, dia);
            }
            if ("mes".equals(periodo)) {
                YearMonth ym = mes == null || mes.isBlank() ? YearMonth.now() : YearMonth.parse(mes);
                return service.gerar("mes", ym.atDay(1), ym.atEndOfMonth());
            }
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data inválida: use AAAA-MM-DD (dia) ou AAAA-MM (mês)");
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período deve ser 'dia' ou 'mes'");
    }
}
