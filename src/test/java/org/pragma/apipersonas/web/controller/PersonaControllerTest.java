package org.pragma.apipersonas.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pragma.apipersonas.domain.model.Persona;
import org.pragma.apipersonas.domain.service.PersonaService;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PersonaController - Unit Tests")
class PersonaControllerTest {

    @Mock
    private PersonaService personaService;

    @InjectMocks
    private PersonaController personaController;

    private MockMvc mockMvc;
    private Persona personaValida;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(personaController).build();

        personaValida = new Persona();
        personaValida.setId(1L);
        personaValida.setNumeroIdentificacion("123456789");
        personaValida.setNombre("Juan Perez");
        personaValida.setEmail("juan.perez@example.com");
    }

    @Test
    @DisplayName("POST /personas - Debe guardar persona exitosamente")
    void guardarPersona_DebeRetornarPersonaGuardada_CuandoEsValida() throws Exception {

        when(personaService.guardarPersona(any(Persona.class))).thenReturn(personaValida);

        String personaJson = "{\"numeroIdentificacion\":\"123456789\",\"nombre\":\"Juan Perez\",\"email\":\"juan.perez@example.com\"}";

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personaJson))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroIdentificacion").value("123456789"))
                .andExpect(jsonPath("$.nombre").value("Juan Perez"))
                .andExpect(jsonPath("$.email").value("juan.perez@example.com"));

        verify(personaService, times(1)).guardarPersona(any(Persona.class));
    }

    @Test
    @DisplayName("POST /personas - Debe retornar 201 CREATED con datos correctos")
    void guardarPersona_DebeRetornar201Created() throws Exception {

        Persona personaGuardada = new Persona();
        personaGuardada.setId(2L);
        personaGuardada.setNumeroIdentificacion("987654321");
        personaGuardada.setNombre("Maria Lopez");
        personaGuardada.setEmail("maria.lopez@example.com");

        when(personaService.guardarPersona(any(Persona.class))).thenReturn(personaGuardada);

        String personaJson = "{\"numeroIdentificacion\":\"987654321\",\"nombre\":\"Maria Lopez\",\"email\":\"maria.lopez@example.com\"}";

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personaJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.numeroIdentificacion").value("987654321"))
                .andExpect(jsonPath("$.nombre").value("Maria Lopez"))
                .andExpect(jsonPath("$.email").value("maria.lopez@example.com"));

        verify(personaService, times(1)).guardarPersona(any(Persona.class));
    }

    @Test
    @DisplayName("POST /personas - Debe validar que el servicio sea llamado")
    void guardarPersona_DebeInvocarServicio() throws Exception {
        when(personaService.guardarPersona(any(Persona.class))).thenReturn(personaValida);

        String personaJson = "{\"numeroIdentificacion\":\"123456789\",\"nombre\":\"Juan Perez\",\"email\":\"juan.perez@example.com\"}";

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personaJson))
                .andExpect(status().isCreated());

        verify(personaService, times(1)).guardarPersona(any(Persona.class));
        verifyNoMoreInteractions(personaService);
    }

    @Test
    @DisplayName("GET /personas/id/{id} - Debe retornar persona cuando existe")
    void consultarPersonaPorId_DebeRetornarPersona_CuandoExiste() throws Exception {

        when(personaService.consultarPersonaPorId(1L)).thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/id/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroIdentificacion").value("123456789"))
                .andExpect(jsonPath("$.nombre").value("Juan Perez"))
                .andExpect(jsonPath("$.email").value("juan.perez@example.com"));

        verify(personaService, times(1)).consultarPersonaPorId(1L);
    }

    @Test
    @DisplayName("GET /personas/id/{id} - Debe retornar 404 cuando no existe")
    void consultarPersonaPorId_DebeRetornar404_CuandoNoExiste() throws Exception {
        when(personaService.consultarPersonaPorId(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/personas/id/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(personaService, times(1)).consultarPersonaPorId(999L);
    }

    @Test
    @DisplayName("GET /personas/id/{id} - Debe retornar 200 OK con persona existente")
    void consultarPersonaPorId_DebeRetornar200OK() throws Exception {

        when(personaService.consultarPersonaPorId(1L)).thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/id/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.numeroIdentificacion").exists())
                .andExpect(jsonPath("$.nombre").exists())
                .andExpect(jsonPath("$.email").exists());

        verify(personaService, times(1)).consultarPersonaPorId(1L);
    }

    @Test
    @DisplayName("GET /personas/identificacion/{numeroIdentificacion} - Debe retornar persona cuando existe")
    void consultarPersonaPorNumeroIdentificacion_DebeRetornarPersona_CuandoExiste() throws Exception {

        when(personaService.consultarPersonaPorNumeroIdentificacion("123456789"))
                .thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/identificacion/123456789")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroIdentificacion").value("123456789"))
                .andExpect(jsonPath("$.nombre").value("Juan Perez"))
                .andExpect(jsonPath("$.email").value("juan.perez@example.com"));

        verify(personaService, times(1)).consultarPersonaPorNumeroIdentificacion("123456789");
    }

    @Test
    @DisplayName("GET /personas/identificacion/{numeroIdentificacion} - Debe retornar 404 cuando no existe")
    void consultarPersonaPorNumeroIdentificacion_DebeRetornar404_CuandoNoExiste() throws Exception {

        when(personaService.consultarPersonaPorNumeroIdentificacion(anyString()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/personas/identificacion/999999999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(personaService, times(1)).consultarPersonaPorNumeroIdentificacion("999999999");
    }

    @Test
    @DisplayName("GET /personas/identificacion/{numeroIdentificacion} - Debe retornar 200 OK con persona existente")
    void consultarPersonaPorNumeroIdentificacion_DebeRetornar200OK() throws Exception {

        when(personaService.consultarPersonaPorNumeroIdentificacion("123456789"))
                .thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/identificacion/123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroIdentificacion").value("123456789"));

        verify(personaService, times(1)).consultarPersonaPorNumeroIdentificacion("123456789");
    }

    @Test
    @DisplayName("GET /personas/identificacion/{numeroIdentificacion} - Debe manejar diferentes numeros de identificacion")
    void consultarPersonaPorNumeroIdentificacion_DebeManjarDiferentesNumeros() throws Exception {

        Persona otraPersona = new Persona();
        otraPersona.setId(3L);
        otraPersona.setNumeroIdentificacion("111222333");
        otraPersona.setNombre("Carlos Gomez");
        otraPersona.setEmail("carlos.gomez@example.com");

        when(personaService.consultarPersonaPorNumeroIdentificacion("111222333"))
                .thenReturn(Optional.of(otraPersona));

        mockMvc.perform(get("/personas/identificacion/111222333"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.numeroIdentificacion").value("111222333"))
                .andExpect(jsonPath("$.nombre").value("Carlos Gomez"))
                .andExpect(jsonPath("$.email").value("carlos.gomez@example.com"));

        verify(personaService, times(1)).consultarPersonaPorNumeroIdentificacion("111222333");
    }


    @Test
    @DisplayName("Verificar que el endpoint POST acepta JSON")
    void guardarPersona_DebeAceptarJSON() throws Exception {

        when(personaService.guardarPersona(any(Persona.class))).thenReturn(personaValida);

        String personaJson = "{\"numeroIdentificacion\":\"123456789\",\"nombre\":\"Juan Perez\",\"email\":\"juan.perez@example.com\"}";

        mockMvc.perform(post("/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(personaJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Verificar que GET retorna JSON")
    void consultarPersonaPorId_DebeRetornarJSON() throws Exception {

        when(personaService.consultarPersonaPorId(1L)).thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/id/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Verificar que no se realizan llamadas adicionales al servicio")
    void verificarNoHayLlamadasAdicionales() throws Exception {

        when(personaService.consultarPersonaPorId(1L)).thenReturn(Optional.of(personaValida));

        mockMvc.perform(get("/personas/id/1"))
                .andExpect(status().isOk());

        verify(personaService, times(1)).consultarPersonaPorId(1L);
        verify(personaService, never()).guardarPersona(any());
        verify(personaService, never()).consultarPersonaPorNumeroIdentificacion(anyString());
    }
}
