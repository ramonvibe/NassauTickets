package com.nassautickets.backend.controller;
import com.nassautickets.backend.entity.Guiche; import com.nassautickets.backend.repository.GuicheRepository;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import java.util.List;
@RestController @RequestMapping("/api/guiches")
public class GuicheController {
 private final GuicheRepository repo; public GuicheController(GuicheRepository repo) { this.repo=repo; }
 @GetMapping public List<Guiche> listar() { return repo.findAll(); }
 @GetMapping("/{numero}") public Guiche buscar(@PathVariable Integer numero) { return repo.findById(numero).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guichê não encontrado")); }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Guiche criar(@RequestBody Guiche item) { return repo.save(item); }
 @PutMapping("/{numero}") public Guiche atualizar(@PathVariable Integer numero, @RequestBody Guiche dados) { Guiche g=buscar(numero); g.setDescricao(dados.getDescricao()); return repo.save(g); }
 @DeleteMapping("/{numero}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Integer numero) { if(!repo.existsById(numero)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); repo.deleteById(numero); }
}
