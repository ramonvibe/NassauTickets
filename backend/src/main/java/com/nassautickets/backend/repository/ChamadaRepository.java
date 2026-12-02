
package com.nassautickets.backend.repository;

import com.nassautickets.backend.entity.Chamada;
import com.nassautickets.backend.entity.Senha;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ChamadaRepository extends JpaRepository<Chamada, Integer> {

    @Query("""
        SELECT COALESCE(MAX(c.numeroChamada), 0)
        FROM Chamada c
        WHERE c.senha.numeroSenha = :numeroSenha
    """)
    Integer buscarUltimoNumeroChamada(
            @Param("numeroSenha") String numeroSenha
    );

    Optional<Chamada> findTopByOrderByDataHoraDescIdChamadaDesc();
}
