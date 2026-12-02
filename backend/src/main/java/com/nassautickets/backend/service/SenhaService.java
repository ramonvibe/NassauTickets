package com.nassautickets.backend.service;

import com.nassautickets.backend.dto.SenhaResponse;
import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import com.nassautickets.backend.repository.SenhaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
public class SenhaService {
    private static final DateTimeFormatter PREFIXO = DateTimeFormatter.ofPattern("yyMMdd");

    private final SenhaRepository senhas;
    private final ExpedienteService expediente;

    public SenhaService(SenhaRepository senhas, ExpedienteService expediente) {
        this.senhas = senhas;
        this.expediente = expediente;
    }

    // Deve ser chamado sob o lock do TotemController (a sequência vem de uma contagem).
    @Transactional
    public SenhaResponse emitir(TipoTicket tipo) {
        if (tipo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o tipo da senha (SP, SG ou SE)");
        if (!expediente.aberto()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Fora do horário de expediente");
        expediente.descartarSobrasDeDiasAnteriores();

        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDate hoje = agora.toLocalDate();
        long emitidasHoje = senhas.countByTipoAndDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThan(
                tipo, hoje.atStartOfDay(), hoje.plusDays(1).atStartOfDay());

        Senha s = new Senha();
        s.setNumeroSenha(numero(hoje, tipo, emitidasHoje + 1));
        s.setTipo(tipo);
        s.setDataHoraEmissao(agora);
        s.setEstado(StatusTicket.EMITIDA);
        s = senhas.save(s);
        // EMITIDA -> AGUARDANDO na mesma transação: o estado gravado no commit é AGUARDANDO.
        s.setEstado(StatusTicket.AGUARDANDO);
        return SenhaResponse.de(s);
    }

    public static String numero(LocalDate data, TipoTicket tipo, long sequencia) {
        return data.format(PREFIXO) + "-" + tipo.name() + String.format("%03d", sequencia);
    }
}
