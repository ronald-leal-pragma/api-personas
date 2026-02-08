package org.pragma.apipersonas.infrastructure.repository;

import org.pragma.apipersonas.domain.model.Persona;
import org.pragma.apipersonas.domain.service.PersonaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PersonaServiceAdapter implements PersonaService {
    private final PersonaRepository personaRepository;

    @Autowired
    public PersonaServiceAdapter(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    public Persona guardarPersona(Persona persona) {
        return personaRepository.save(persona);
    }

    @Override
    public Optional<Persona> consultarPersonaPorNumeroIdentificacion(String numeroIdentificacion) {
        return personaRepository.findByNumeroIdentificacion(numeroIdentificacion);
    }

    @Override
    public Optional<Persona> consultarPersonaPorId(Long id) {
        return personaRepository.findById(id);
    }
}
