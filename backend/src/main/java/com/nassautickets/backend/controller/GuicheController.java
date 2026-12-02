package com.nassautickets.backend.controller;

import com.nassautickets.backend.entity.Guiche;
import com.nassautickets.backend.repository.ChamadaRepository;
import com.nassautickets.backend.repository.GuicheRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/guiches")
public class GuicheController {

    public record GuicheDto(Integer numeroGuiche, String descricao) {
        static GuicheDto de(Guiche g) {
            return new GuicheDto(g.getNumeroGuiche(), g.getDescricao());
        }
    }

    private final GuicheRepository repo;
    private final ChamadaRepository chamadas;

    public GuicheController(GuicheRepository repo, ChamadaRepository chamadas) {
        this.repo = repo;
        this.chamadas = chamadas;
    }

    @GetMapping
    public List<GuicheDto> listar() {
        return repo.findAll(Sort.by("numeroGuiche")).stream().map(GuicheDto::de).toList();
    }

    @GetMapping("/{numero}")
    public GuicheDto buscar(@PathVariable Integer numero) {
        return GuicheDto.de(encontrar(numero));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuicheDto criar(@RequestBody GuicheDto req) {
        if (req == null || req.numeroGuiche() == null || req.numeroGuiche() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um número de guichê válido");
        }
        validarDescricao(req.descricao());
        if (repo.existsById(req.numeroGuiche())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um guichê com esse número");
        Guiche g = new Guiche();
        g.setNumeroGuiche(req.numeroGuiche());
        g.setDescricao(req.descricao().trim());
        return GuicheDto.de(repo.save(g));
    }

    @PutMapping("/{numero}")
    public GuicheDto atualizar(@PathVariable Integer numero, @RequestBody GuicheDto req) {
        validarDescricao(req == null ? null : req.descricao());
        Guiche g = encontrar(numero);
        g.setDescricao(req.descricao().trim());
        return GuicheDto.de(repo.save(g));
    }

    @DeleteMapping("/{numero}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer numero) {
        encontrar(numero);
        if (chamadas.existsByGuicheNumeroGuiche(numero)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Guichê possui chamadas registradas e não pode ser excluído");
        }
        repo.deleteById(numero);
    }

    private Guiche encontrar(Integer numero) {
        return repo.findById(numero).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guichê não encontrado"));
    }

    private static void validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a descrição");
        if (descricao.trim().length() > 30) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Descrição deve ter até 30 caracteres");
    }
}
