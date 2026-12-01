package com.nassautickets.backend.controller;
import com.nassautickets.backend.dto.AtendimentoRequest; import com.nassautickets.backend.entity.*; import com.nassautickets.backend.repository.*; import com.nassautickets.backend.enums.StatusTicket;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import java.time.LocalDateTime; import java.util.List;
@RestController @RequestMapping("/api/atendimentos")
public class AtendimentoController {
 private final AtendimentoRepository repo; private final ChamadaRepository chamadas; private final SenhaRepository senhas;
 public AtendimentoController(AtendimentoRepository r, ChamadaRepository c, SenhaRepository s) { repo=r; chamadas=c; senhas=s; }
 @GetMapping public List<Atendimento> listar() { return repo.findAll(); }
 @GetMapping("/{id}") public Atendimento buscar(@PathVariable Integer id) { return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado")); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Atendimento iniciar(@RequestBody AtendimentoRequest req) {
  Chamada chamada=chamadas.findById(req.idChamada()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chamada não encontrada"));
  Atendimento a=new Atendimento(); a.setChamada(chamada); a.setDataHoraInicio(req.dataHoraInicio()==null?LocalDateTime.now():req.dataHoraInicio()); a.setDataHoraFim(req.dataHoraFim());
  Senha s=chamada.getSenha(); s.setEstado(StatusTicket.EM_ATENDIMENTO); senhas.save(s); return repo.save(a);
 }
 @PatchMapping("/{id}/finalizar") public Atendimento finalizar(@PathVariable Integer id) { Atendimento a=buscar(id); if(a.getDataHoraFim()!=null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Atendimento já finalizado"); a.setDataHoraFim(LocalDateTime.now()); Senha s=a.getChamada().getSenha(); s.setEstado(StatusTicket.ATENDIDO); senhas.save(s); return repo.save(a); }
}
