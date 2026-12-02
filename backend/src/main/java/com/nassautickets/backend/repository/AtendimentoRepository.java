package com.nassautickets.backend.repository;

import com.nassautickets.backend.entity.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Integer> {

    Optional<Atendimento> findFirstByChamadaIdChamadaOrderByIdAtendimentoDesc(Integer idChamada);

    @Query("select a from Atendimento a where a.chamada.senha.dataHoraEmissao >= :inicio and a.chamada.senha.dataHoraEmissao < :fim order by a.idAtendimento")
    List<Atendimento> doPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
