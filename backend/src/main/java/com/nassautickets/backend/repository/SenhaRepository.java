package com.nassautickets.backend.repository;
import com.nassautickets.backend.entity.Senha;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SenhaRepository extends JpaRepository<Senha, String> {}
