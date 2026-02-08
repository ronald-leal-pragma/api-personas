package org.pragma.apipersonas.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HealthController - Unit Tests")
class HealthControllerTest {

    @InjectMocks
    private HealthController healthController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(healthController).build();
    }

    @Test
    @DisplayName("GET /health - Debe retornar 200 OK con mensaje 'Servicio Activo'")
    void checkHealth_DebeRetornar200OK_ConMensajeServicioActivo() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("Servicio Activo"));
    }

    @Test
    @DisplayName("GET /health - Debe retornar status 200")
    void checkHealth_DebeRetornarStatus200() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("GET /health - Debe retornar exactamente el texto 'Servicio Activo'")
    void checkHealth_DebeRetornarTextoExacto() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(is("Servicio Activo")));
    }

    @Test
    @DisplayName("GET /health - Debe responder sin parametros")
    void checkHealth_DebeResponderSinParametros() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Servicio Activo"));
    }

    @Test
    @DisplayName("GET /health - Debe ser accessible sin autenticacion")
    void checkHealth_DebeSerAccesibleSinAutenticacion() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /health - Debe retornar contenido de tipo texto")
    void checkHealth_DebeRetornarContenidoTexto() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN));
    }

    @Test
    @DisplayName("GET /health - Respuesta debe contener 'Servicio'")
    void checkHealth_RespuestaDebeContenerServicio() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Servicio")));
    }

    @Test
    @DisplayName("GET /health - Respuesta debe contener 'Activo'")
    void checkHealth_RespuestaDebeContenerActivo() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Activo")));
    }

    @Test
    @DisplayName("GET /health - Debe ser idempotente")
    void checkHealth_DebeSerIdempotente() throws Exception {
        // Primera llamada
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Servicio Activo"));

        // Segunda llamada - debe retornar lo mismo
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Servicio Activo"));

        // Tercera llamada - debe retornar lo mismo
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Servicio Activo"));
    }

    @Test
    @DisplayName("GET /health - Endpoint debe existir y estar mapeado")
    void checkHealth_EndpointDebeExistir() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /health - No debe retornar headers adicionales innecesarios")
    void checkHealth_NoDebeRetornarHeadersAdicionales() throws Exception {
        // When & Then
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("X-Custom-Header"));
    }

    @Test
    @DisplayName("GET /health - Debe responder rapidamente (healthcheck)")
    void checkHealth_DebeResponderRapidamente() throws Exception {
        // When & Then
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Servicio Activo"));

        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        // Un healthcheck debe responder en menos de 1 segundo
        assert responseTime < 1000 : "Health check took too long: " + responseTime + "ms";
    }

    @Test
    @DisplayName("GET /health - Multiples llamadas consecutivas deben funcionar")
    void checkHealth_MultiplesLlamadasConsecutivas() throws Exception {
        // Simular multiples llamadas de healthcheck
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Servicio Activo"));
        }
    }

    @Test
    @DisplayName("GET /health - Debe funcionar con diferentes configuraciones de headers")
    void checkHealth_DebeFuncionarConDiferentesHeaders() throws Exception {
        // Sin headers
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());

        // Con Accept header
        mockMvc.perform(get("/health")
                        .header("Accept", "*/*"))
                .andExpect(status().isOk());

        // Con User-Agent
        mockMvc.perform(get("/health")
                        .header("User-Agent", "HealthChecker/1.0"))
                .andExpect(status().isOk());
    }
}
