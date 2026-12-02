
package com.nassautickets.backend.repository;

import com.nassautickets.backend.entity.Senha;
import com.nassautickets.backend.enums.StatusTicket;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SenhaRepository extends JpaRepository<Senha, String> {

    @Modifying
    @Query(value = """
        INSERT INTO sequencia_senha
        (data_referencia, tipo, ultimo_numero)
        VALUES (:data, :tipo, 1)
        ON DUPLICATE KEY UPDATE
        ultimo_numero = ultimo_numero + 1
        """, nativeQuery = true)
    void incrementarSequencia(
            @Param("data") LocalDate data,
            @Param("tipo") String tipo
    );

    @Query(value = """
        SELECT ultimo_numero
        FROM sequencia_senha
        WHERE data_referencia = :data
        AND tipo = :tipo
        """, nativeQuery = true)
    Integer buscarSequencia(
            @Param("data") LocalDate data,
            @Param("tipo") String tipo
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM Senha s
        WHERE s.estado = :estado
        ORDER BY s.dataHoraEmissao ASC
    """)
    List<Senha> buscarSenhasParaChamada(
            @Param("estado") StatusTicket estado
    );
}
