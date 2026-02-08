package org.pragma.apipersonas.web.controller;

import jakarta.validation.Valid;
import org.pragma.apipersonas.domain.model.Persona;
import org.pragma.apipersonas.domain.service.PersonaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/personas")
@Validated
public class PersonaController {
    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }

    @PostMapping
    public ResponseEntity<Persona> guardarPersona(@Valid @RequestBody Persona persona) {
        Persona guardada = personaService.guardarPersona(persona);
        return new ResponseEntity<>(guardada, HttpStatus.CREATED);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Persona> consultarPersonaPorId(@PathVariable Long id) {
        Optional<Persona> persona = personaService.consultarPersonaPorId(id);
        return persona.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/identificacion/{numeroIdentificacion}")
    public ResponseEntity<Persona> consultarPersonaPorNumeroIdentificacion(@PathVariable String numeroIdentificacion) {
        Optional<Persona> persona = personaService.consultarPersonaPorNumeroIdentificacion(numeroIdentificacion);
        return persona.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
