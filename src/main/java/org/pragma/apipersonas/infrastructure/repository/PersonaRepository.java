package org.pragma.apipersonas.infrastructure.repository;

import org.pragma.apipersonas.domain.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {
    Optional<Persona> findByNumeroIdentificacion(String numeroIdentificacion);
}
