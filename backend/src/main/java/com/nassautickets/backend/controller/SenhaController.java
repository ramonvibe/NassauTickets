package com.nassautickets.backend.controller;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.repository.SenhaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/senhas")
public class SenhaController {
 private final SenhaRepository repo;
 public SenhaController(SenhaRepository repo) { this.repo = repo; }
 @GetMapping public List<Senha> listar() { return repo.findAll(); }
 @GetMapping("/{numero}") public Senha buscar(@PathVariable String numero) { return repo.findById(numero).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Senha não encontrada")); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Senha criar(@RequestBody Senha senha) { if (senha.getNumeroSenha() == null || senha.getNumeroSenha().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "numeroSenha é obrigatório"); return repo.save(senha); }
 @PutMapping("/{numero}") public Senha atualizar(@PathVariable String numero, @RequestBody Senha dados) { Senha atual = buscar(numero); atual.setEstado(dados.getEstado()); atual.setTipo(dados.getTipo()); atual.setDataHoraEmissao(dados.getDataHoraEmissao()); return repo.save(atual); }
 @DeleteMapping("/{numero}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable String numero) { if (!repo.existsById(numero)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); repo.deleteById(numero); }
}
