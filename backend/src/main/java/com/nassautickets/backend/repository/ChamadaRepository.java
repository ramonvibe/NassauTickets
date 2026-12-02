package com.nassautickets.backend.repository;

import com.nassautickets.backend.entity.Chamada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChamadaRepository extends JpaRepository<Chamada, Integer> {

    // Última chamada do atendente (por id: chamadas reais sempre têm id maior que as anteriores).
    Optional<Chamada> findFirstByAtendenteLoginOrderByIdChamadaDesc(String login);

    // Última primeira chamada do dia, usada na regra de prioridade.
    Optional<Chamada> findFirstByNumeroChamadaAndDataHoraGreaterThanEqualOrderByIdChamadaDesc(Integer numeroChamada, LocalDateTime inicio);

    List<Chamada> findTop20ByOrderByDataHoraDescIdChamadaDesc();

    boolean existsByAtendenteLogin(String login);

    boolean existsByGuicheNumeroGuiche(Integer numeroGuiche);

    @Query("select c from Chamada c where c.senha.dataHoraEmissao >= :inicio and c.senha.dataHoraEmissao < :fim order by c.dataHora, c.idChamada")
    List<Chamada> doPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
}
