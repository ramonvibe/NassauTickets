package com.nassautickets.backend.controller;
import com.nassautickets.backend.dto.ChamadaRequest; import com.nassautickets.backend.entity.*; import com.nassautickets.backend.repository.*;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import java.time.LocalDateTime; import java.util.List;
@RestController @RequestMapping("/api/chamadas")
public class ChamadaController {
 private final ChamadaRepository chamadas; private final SenhaRepository senhas; private final AtendenteRepository atendentes; private final GuicheRepository guiches;
 public ChamadaController(ChamadaRepository c, SenhaRepository s, AtendenteRepository a, GuicheRepository g) { chamadas=c; senhas=s; atendentes=a; guiches=g; }
 @GetMapping public List<Chamada> listar() { return chamadas.findAll(); }
 @GetMapping("/{id}") public Chamada buscar(@PathVariable Integer id) { return chamadas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamada não encontrada")); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Chamada criar(@RequestBody ChamadaRequest req) {
  Senha senha=senhas.findById(req.numeroSenha()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha não encontrada"));
  Atendente atendente=atendentes.findById(req.login()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Atendente não encontrado"));
  Guiche guiche=guiches.findById(req.numeroGuiche()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Guichê não encontrado"));
  Chamada c=new Chamada(); c.setDataHora(req.dataHora()==null?LocalDateTime.now():req.dataHora()); c.setNumeroChamada(req.numeroChamada()); c.setSenha(senha); c.setAtendente(atendente); c.setGuiche(guiche); senha.setEstado(com.nassautickets.backend.enums.StatusTicket.CHAMADO); senhas.save(senha); return chamadas.save(c);
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Integer id) { if(!chamadas.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); chamadas.deleteById(id); }
}
