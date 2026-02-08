package org.pragma.apipersonas.domain.service;

import org.pragma.apipersonas.domain.model.Persona;

import java.util.Optional;

public interface PersonaService {
    Persona guardarPersona(Persona persona);
    Optional<Persona> consultarPersonaPorNumeroIdentificacion(String numeroIdentificacion);
    Optional<Persona> consultarPersonaPorId(Long id);
}
