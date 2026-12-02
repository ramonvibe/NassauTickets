package com.nassautickets.backend.repository;

import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;
import com.nassautickets.backend.enums.TipoTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SenhaRepository extends JpaRepository<Senha, String> {

    // Trava a linha escolhida; SKIP LOCKED faz outro atendente pular para a seguinte em vez de esperar.
    @Query(value = "SELECT * FROM senha WHERE estado='AGUARDANDO' AND tipo=:tipo AND data_hora_emissao >= :hoje "
            + "ORDER BY data_hora_emissao, numero_senha LIMIT 1 FOR UPDATE SKIP LOCKED", nativeQuery = true)
    Optional<Senha> proximaParaChamar(@Param("tipo") String tipo, @Param("hoje") LocalDateTime hoje);

    long countByTipoAndDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThan(TipoTicket tipo, LocalDateTime inicio, LocalDateTime fim);

    long countByEstadoAndTipoAndDataHoraEmissaoGreaterThanEqual(StatusTicket estado, TipoTicket tipo, LocalDateTime inicio);

    boolean existsByDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThan(LocalDateTime inicio, LocalDateTime fim);

    List<Senha> findByDataHoraEmissaoGreaterThanEqualAndDataHoraEmissaoLessThanOrderByDataHoraEmissaoAscNumeroSenhaAsc(LocalDateTime inicio, LocalDateTime fim);

    @Transactional
    @Modifying
    @Query("update Senha s set s.estado = :novo where s.estado = :atual and s.dataHoraEmissao < :limite")
    int mudarEstadoEmitidasAntes(@Param("atual") StatusTicket atual, @Param("novo") StatusTicket novo, @Param("limite") LocalDateTime limite);
}
