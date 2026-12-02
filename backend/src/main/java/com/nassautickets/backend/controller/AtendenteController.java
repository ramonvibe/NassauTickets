package com.nassautickets.backend.controller;

import com.nassautickets.backend.entity.Atendente;
import com.nassautickets.backend.repository.AtendenteRepository;
import com.nassautickets.backend.repository.ChamadaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/atendentes")
public class AtendenteController {

    public record AtendenteRequest(String login, String nome, String perfil, String senha) {}

    public record AtendenteResponse(String login, String nome, String perfil) {
        static AtendenteResponse de(Atendente a) {
            return new AtendenteResponse(a.getLogin(), a.getNome(), a.getPerfil());
        }
    }

    private final AtendenteRepository repo;
    private final ChamadaRepository chamadas;
    private final BCryptPasswordEncoder encoder;

    public AtendenteController(AtendenteRepository repo, ChamadaRepository chamadas, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.chamadas = chamadas;
        this.encoder = encoder;
    }

    @GetMapping
    public List<AtendenteResponse> listar() {
        return repo.findAll().stream().map(AtendenteResponse::de).toList();
    }

    @GetMapping("/{login}")
    public AtendenteResponse buscar(@PathVariable String login) {
        return AtendenteResponse.de(encontrar(login));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtendenteResponse criar(@RequestBody AtendenteRequest req) {
        if (req == null || vazio(req.login())) throw erro(HttpStatus.BAD_REQUEST, "Informe o login");
        if (vazio(req.senha())) throw erro(HttpStatus.BAD_REQUEST, "Informe a senha");
        validar(req);
        if (repo.existsById(req.login())) throw erro(HttpStatus.CONFLICT, "Já existe um atendente com esse login");
        Atendente a = new Atendente();
        a.setLogin(req.login().trim());
        a.setNome(req.nome().trim());
        a.setPerfil(req.perfil());
        a.setSenhaAcesso(encoder.encode(req.senha()));
        return AtendenteResponse.de(repo.save(a));
    }

    /** A senha é opcional na edição: em branco mantém a atual. */
    @PutMapping("/{login}")
    public AtendenteResponse atualizar(@PathVariable String login, @RequestBody AtendenteRequest req) {
        if (req == null) throw erro(HttpStatus.BAD_REQUEST, "Corpo da requisição vazio");
        validar(req);
        Atendente a = encontrar(login);
        a.setNome(req.nome().trim());
        a.setPerfil(req.perfil());
        if (!vazio(req.senha())) a.setSenhaAcesso(encoder.encode(req.senha()));
        return AtendenteResponse.de(repo.save(a));
    }

    @DeleteMapping("/{login}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String login) {
        encontrar(login);
        if (chamadas.existsByAtendenteLogin(login)) {
            throw erro(HttpStatus.CONFLICT, "Atendente possui chamadas registradas e não pode ser excluído");
        }
        repo.deleteById(login);
    }

    private Atendente encontrar(String login) {
        return repo.findById(login).orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Atendente não encontrado"));
    }

    private static void validar(AtendenteRequest req) {
        if (vazio(req.nome())) throw erro(HttpStatus.BAD_REQUEST, "Informe o nome");
        if (!"ATENDENTE".equals(req.perfil()) && !"GESTOR".equals(req.perfil())) {
            throw erro(HttpStatus.BAD_REQUEST, "Perfil deve ser ATENDENTE ou GESTOR");
        }
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }

    private static ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}
