package com.nassautickets.backend.controller;
import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.repository.AtendenteRepository;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import com.nassautickets.backend.dto.LoginRequest;

@RestController @RequestMapping("/api/atendentes")
public class AtendenteController {
 private final AtendenteRepository repo; public AtendenteController(AtendenteRepository repo) { this.repo=repo; }
 @PostMapping("/login")
 public Atendente login(@RequestBody LoginRequest dados) {
  Atendente atendente = repo.findById(dados.login())
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.UNAUTHORIZED, "Login ou senha incorretos"
          ));

  if (!atendente.getSenhaAcesso().equals(dados.senhaAcesso())) {
   throw new ResponseStatusException(
           HttpStatus.UNAUTHORIZED, "Login ou senha incorretos"
   );
  }

  return atendente;
 }
 @GetMapping public List<Atendente> listar() { return repo.findAll(); }
 @GetMapping("/{login}") public Atendente buscar(@PathVariable String login) { return repo.findById(login).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendente não encontrado")); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Atendente criar(@RequestBody Atendente item) { return repo.save(item); }
 @PutMapping("/{login}") public Atendente atualizar(@PathVariable String login, @RequestBody Atendente dados) { Atendente a=buscar(login); a.setNome(dados.getNome()); a.setPerfil(dados.getPerfil()); a.setSenhaAcesso(dados.getSenhaAcesso()); return repo.save(a); }
 @DeleteMapping("/{login}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable String login) { if(!repo.existsById(login)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); repo.deleteById(login); }
}
