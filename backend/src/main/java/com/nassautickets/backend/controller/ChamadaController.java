
package com.nassautickets.backend.controller;

import com.nassautickets.backend.dto.ChamadaRequest;
import com.nassautickets.backend.entity.Chamada;
import com.nassautickets.backend.repository.ChamadaRepository;
import com.nassautickets.backend.service.ChamadaService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chamadas")
public class ChamadaController {

 private final ChamadaRepository chamadas;
 private final ChamadaService chamadaService;

 public ChamadaController(
         ChamadaRepository chamadas,
         ChamadaService chamadaService
 ) {
  this.chamadas = chamadas;
  this.chamadaService = chamadaService;
 }

 @GetMapping
 public List<Chamada> listar() {
  return chamadas.findAll();
 }

 @GetMapping("/{id}")
 public Chamada buscar(@PathVariable Integer id) {
  return chamadas.findById(id)
          .orElseThrow(() -> new RuntimeException(
                  "Chamada não encontrada."
          ));
 }

 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public Chamada chamarProxima(@RequestBody ChamadaRequest request) {
  return chamadaService.chamarProxima(
          request.login(),
          request.numeroGuiche()
  );
 }
}
