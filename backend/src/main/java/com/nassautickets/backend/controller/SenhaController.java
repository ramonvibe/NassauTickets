package com.nassautickets.backend.controller;

import com.nassautickets.backend.dto.EmissaoSenhaRequest;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.repository.SenhaRepository;
import com.nassautickets.backend.service.EmissaoSenhaService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/senhas")
public class SenhaController {

 private final SenhaRepository repo;
 private final EmissaoSenhaService emissaoService;

 public SenhaController(
         SenhaRepository repo,
         EmissaoSenhaService emissaoService
 ) {
  this.repo = repo;
  this.emissaoService = emissaoService;
 }

 @GetMapping
 public List<Senha> listar() {
  return repo.findAll();
 }

 @GetMapping("/{numero}")
 public Senha buscar(@PathVariable String numero) {
  return repo.findById(numero)
          .orElseThrow(() -> new RuntimeException("Senha não encontrada"));
 }

 @PostMapping("/emitir")
 @ResponseStatus(HttpStatus.CREATED)
 public Senha emitir(@RequestBody EmissaoSenhaRequest request) {
  return emissaoService.emitir(request);
 }
}