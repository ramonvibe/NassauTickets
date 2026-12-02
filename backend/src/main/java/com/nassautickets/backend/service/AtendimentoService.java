package com.nassautickets.backend.service;

import com.nassautickets.backend.dto.AtualResponse;
import com.nassautickets.backend.entity.*;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AtendimentoService {
    private final SenhaRepository senhas;
    private final ChamadaRepository chamadas;
    private final AtendimentoRepository atendimentos;
    private final AtendenteRepository atendentes;
    private final GuicheRepository guiches;
    private final ExpedienteService expediente;

    public AtendimentoService(SenhaRepository senhas, ChamadaRepository chamadas, AtendimentoRepository atendimentos,
                              AtendenteRepository atendentes, GuicheRepository guiches, ExpedienteService expediente) {
        this.senhas = senhas;
        this.chamadas = chamadas;
        this.atendimentos = atendimentos;
        this.atendentes = atendentes;
        this.guiches = guiches;
        this.expediente = expediente;
    }

    /** Regra [SP] -> [SE|SG] -> [SP]: se a última primeira chamada do dia foi SP, a ordem é SE, SG, SP; senão SP, SE, SG. */
    public static List<TipoTicket> ordemPrioridade(TipoTicket ultimoTipoChamado) {
        if (ultimoTipoChamado == TipoTicket.SP) return List.of(TipoTicket.SE, TipoTicket.SG, TipoTicket.SP);
        return List.of(TipoTicket.SP, TipoTicket.SE, TipoTicket.SG);
    }

    @Transactional(readOnly = true)
    public AtualResponse atual(String login) {
        Chamada c = chamadaAtual(login);
        return c == null ? null : AtualResponse.de(c);
    }

    /** Devolve null quando a fila está vazia (controller responde 204). */
    @Transactional
    public AtualResponse chamarProxima(String login, Integer numeroGuiche) {
        if (!expediente.aberto()) throw conflito("Fora do horário de expediente");
        if (numeroGuiche == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o número do guichê");
        Guiche guiche = guiches.findById(numeroGuiche)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guichê não encontrado"));
        Atendente atendente = atendentes.findById(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        Chamada atual = chamadaAtual(login);
        if (atual != null) {
            StatusTicket estado = atual.getSenha().getEstado();
            if (estado == StatusTicket.CHAMADA) throw conflito("Chame a senha " + atual.getSenha().getNumeroSenha() + " novamente antes de chamar a próxima");
            if (estado == StatusTicket.EM_ATENDIMENTO) throw conflito("Finalize o atendimento da senha " + atual.getSenha().getNumeroSenha() + " antes de chamar a próxima");
            // CHAMADA_NOVAMENTE: duas chamadas sem resposta
            atual.getSenha().setEstado(StatusTicket.NAO_COMPARECEU);
        }

        expediente.descartarSobrasDeDiasAnteriores();
        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        TipoTicket ultimoTipo = chamadas
                .findFirstByNumeroChamadaAndDataHoraGreaterThanEqualOrderByIdChamadaDesc(1, LocalDate.now().atStartOfDay())
                .map(c -> c.getSenha().getTipo())
                .orElse(null);

        Senha proxima = null;
        for (TipoTicket tipo : ordemPrioridade(ultimoTipo)) {
            proxima = senhas.proximaParaChamar(tipo.name(), java.time.LocalDate.now().atStartOfDay()).orElse(null);
            if (proxima != null) break;
        }
        if (proxima == null) return null;

        proxima.setEstado(StatusTicket.CHAMADA);
        Chamada nova = novaChamada(proxima, guiche, atendente, 1, agora);
        return AtualResponse.de(nova);
    }

    @Transactional
    public AtualResponse chamarNovamente(String login) {
        Chamada atual = chamadaAtual(login);
        if (atual == null || atual.getSenha().getEstado() != StatusTicket.CHAMADA) {
            throw conflito("Só é possível chamar novamente uma senha no estado CHAMADA");
        }
        atual.getSenha().setEstado(StatusTicket.CHAMADA_NOVAMENTE);
        Chamada nova = novaChamada(atual.getSenha(), atual.getGuiche(), atual.getAtendente(), 2,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return AtualResponse.de(nova);
    }

    @Transactional
    public AtualResponse iniciar(String login) {
        Chamada atual = chamadaAtual(login);
        StatusTicket estado = atual == null ? null : atual.getSenha().getEstado();
        if (estado != StatusTicket.CHAMADA && estado != StatusTicket.CHAMADA_NOVAMENTE) {
            throw conflito("Só é possível iniciar o atendimento de uma senha chamada");
        }
        Atendimento a = new Atendimento();
        a.setChamada(atual);
        a.setDataHoraInicio(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        atendimentos.save(a);
        atual.getSenha().setEstado(StatusTicket.EM_ATENDIMENTO);
        return AtualResponse.de(atual);
    }

    @Transactional
    public AtualResponse finalizar(String login) {
        Chamada atual = chamadaAtual(login);
        if (atual == null || atual.getSenha().getEstado() != StatusTicket.EM_ATENDIMENTO) {
            throw conflito("Não há atendimento em andamento para finalizar");
        }
        Atendimento a = atendimentos.findFirstByChamadaIdChamadaOrderByIdAtendimentoDesc(atual.getIdChamada())
                .orElseThrow(() -> conflito("Atendimento não encontrado para a chamada atual"));
        a.setDataHoraFim(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        atual.getSenha().setEstado(StatusTicket.ATENDIDA);
        return AtualResponse.de(atual);
    }

    private Chamada chamadaAtual(String login) {
        Chamada c = chamadas.findFirstByAtendenteLoginOrderByIdChamadaDesc(login).orElse(null);
        if (c == null) return null;
        StatusTicket e = c.getSenha().getEstado();
        boolean emAndamento = e == StatusTicket.CHAMADA || e == StatusTicket.CHAMADA_NOVAMENTE || e == StatusTicket.EM_ATENDIMENTO;
        return emAndamento ? c : null;
    }

    private Chamada novaChamada(Senha senha, Guiche guiche, Atendente atendente, int numero, LocalDateTime quando) {
        Chamada c = new Chamada();
        c.setSenha(senha);
        c.setGuiche(guiche);
        c.setAtendente(atendente);
        c.setNumeroChamada(numero);
        c.setDataHora(quando);
        return chamadas.save(c);
    }

    private static ResponseStatusException conflito(String mensagem) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }
}
