package org.pragma.apipersonas.web.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler - Unit Tests")
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Test
    @DisplayName("Debe manejar MethodArgumentNotValidException y retornar 400 BAD REQUEST")
    void handleValidationExceptions_DebeRetornar400ConErroresDeValidacion() {

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("persona", "nombre", "El nombre no puede estar vacío"));
        fieldErrors.add(new FieldError("persona", "email", "El email debe ser válido"));

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("El nombre no puede estar vacío", response.getBody().get("nombre"));
        assertEquals("El email debe ser válido", response.getBody().get("email"));

        verify(ex, times(1)).getBindingResult();
        verify(bindingResult, times(1)).getFieldErrors();
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentNotValidException con un solo campo inválido")
    void handleValidationExceptions_ConUnSoloCampoInvalido() {
        
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("persona", "numeroIdentificacion", "El número de identificación es obligatorio"));

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);
        
        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertTrue(response.getBody().containsKey("numeroIdentificacion"));
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentNotValidException sin errores")
    void handleValidationExceptions_SinErrores() {
        
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(new ArrayList<>());
        
        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(0, response.getBody().size());
    }
    
    @Test
    @DisplayName("Debe manejar MethodArgumentTypeMismatchException y retornar 400 BAD REQUEST")
    void handleTypeMismatch_DebeRetornar400ConMensajeDeError() {
 
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getMessage()).thenReturn("Failed to convert value of type 'java.lang.String' to required type 'java.lang.Long'");
        
        ResponseEntity<String> response = exceptionHandler.handleTypeMismatch(ex);
        
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Tipo de argumento inválido"));
        assertTrue(response.getBody().contains("java.lang.String"));

        verify(ex, atLeastOnce()).getMessage();
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentTypeMismatchException con mensaje personalizado")
    void handleTypeMismatch_ConMensajePersonalizado() {
        
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getMessage()).thenReturn("Invalid ID format");
        
        ResponseEntity<String> response = exceptionHandler.handleTypeMismatch(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Invalid ID format"));
    }


    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException y retornar 409 CONFLICT")
    void handleDataIntegrityViolation_DebeRetornar409ConDetalles() {

        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        when(ex.getMessage()).thenReturn("could not execute statement; constraint violation");

        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);
        
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("DataIntegrityViolation", response.getBody().getError());
        assertEquals("Violación de integridad de datos", response.getBody().getMessage());
        assertEquals(409, response.getBody().getStatus());

        verify(ex, atLeastOnce()).getMessage();
        verify(ex, atLeastOnce()).getRootCause();
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException con causa raíz")
    void handleDataIntegrityViolation_ConCausaRaiz() {

        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        Throwable rootCause = new RuntimeException("ERROR: duplicate key value violates unique constraint");

        when(ex.getMessage()).thenReturn("could not execute statement");
        when(ex.getRootCause()).thenReturn(rootCause);
        
        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);
        
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getDetail().contains("duplicate key"));
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException sin causa raíz")
    void handleDataIntegrityViolation_SinCausaRaiz() {

        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        when(ex.getMessage()).thenReturn("Constraint violation");
        when(ex.getRootCause()).thenReturn(null);
        
        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);
        
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Constraint violation", response.getBody().getDetail());
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException cuando causa raíz tiene mensaje vacío")
    void handleDataIntegrityViolation_CausaRaizConMensajeVacio() {

        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        Throwable rootCause = mock(Throwable.class);

        when(ex.getMessage()).thenReturn("Original message");
        when(ex.getRootCause()).thenReturn(rootCause);
        when(rootCause.getMessage()).thenReturn("");

        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);
        
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Original message", response.getBody().getDetail());
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException cuando causa raíz tiene mensaje null")
    void handleDataIntegrityViolation_CausaRaizConMensajeNull() {

        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        Throwable rootCause = mock(Throwable.class);

        when(ex.getMessage()).thenReturn("Original message");
        when(ex.getRootCause()).thenReturn(rootCause);
        when(rootCause.getMessage()).thenReturn(null);

        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Original message", response.getBody().getDetail());
    }


    @Test
    @DisplayName("Debe manejar HttpRequestMethodNotSupportedException y retornar 405 METHOD NOT ALLOWED")
    void handleMethodNotSupported_DebeRetornar405() {

        HttpRequestMethodNotSupportedException ex = mock(HttpRequestMethodNotSupportedException.class);
        when(ex.getMessage()).thenReturn("Request method 'DELETE' not supported");

        
        ResponseEntity<String> response = exceptionHandler.handleMethodNotSupported(ex);

        
        assertNotNull(response);
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertTrue(response.getBody().contains("Método HTTP no soportado"));
        assertTrue(response.getBody().contains("DELETE"));

        verify(ex, atLeastOnce()).getMessage();
    }

    @Test
    @DisplayName("Debe manejar HttpRequestMethodNotSupportedException para método POST no soportado")
    void handleMethodNotSupported_MetodoPost() {
       
        HttpRequestMethodNotSupportedException ex = mock(HttpRequestMethodNotSupportedException.class);
        when(ex.getMessage()).thenReturn("Request method 'POST' not supported");

        
        ResponseEntity<String> response = exceptionHandler.handleMethodNotSupported(ex);

        
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertTrue(response.getBody().contains("POST"));
    }

    @Test
    @DisplayName("Debe manejar NoHandlerFoundException y retornar 404 NOT FOUND")
    void handleNoHandlerFound_DebeRetornar404() {
       
        NoHandlerFoundException ex = mock(NoHandlerFoundException.class);
        when(ex.getRequestURL()).thenReturn("/api/endpoint-inexistente");

        
        ResponseEntity<String> response = exceptionHandler.handleNoHandlerFound(ex);

        
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("No se encontró el endpoint"));
        assertTrue(response.getBody().contains("/api/endpoint-inexistente"));

        verify(ex, atLeastOnce()).getRequestURL();
    }

    @Test
    @DisplayName("Debe manejar NoHandlerFoundException para diferentes URLs")
    void handleNoHandlerFound_DiferentesUrls() {
       
        NoHandlerFoundException ex = mock(NoHandlerFoundException.class);
        when(ex.getRequestURL()).thenReturn("/personas/invalid");

        
        ResponseEntity<String> response = exceptionHandler.handleNoHandlerFound(ex);

        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("/personas/invalid"));
    }

    @Test
    @DisplayName("Debe manejar Exception genérica y retornar 500 INTERNAL SERVER ERROR")
    void handleAllExceptions_DebeRetornar500() {
       
        Exception ex = new Exception("Error inesperado en el sistema");

        
        ResponseEntity<String> response = exceptionHandler.handleAllExceptions(ex);

        
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Error interno del servidor"));
        assertTrue(response.getBody().contains("Error inesperado en el sistema"));
    }

    @Test
    @DisplayName("Debe manejar NullPointerException como excepción genérica")
    void handleAllExceptions_NullPointerException() {
       
        Exception ex = new NullPointerException("Valor nulo no esperado");

        
        ResponseEntity<String> response = exceptionHandler.handleAllExceptions(ex);

        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Valor nulo no esperado"));
    }

    @Test
    @DisplayName("Debe manejar RuntimeException como excepción genérica")
    void handleAllExceptions_RuntimeException() {
       
        Exception ex = new RuntimeException("Error de ejecución");

        
        ResponseEntity<String> response = exceptionHandler.handleAllExceptions(ex);

        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Error de ejecución"));
    }

    @Test
    @DisplayName("Debe manejar Exception con mensaje null")
    void handleAllExceptions_ConMensajeNull() {
       
        Exception ex = new Exception((String) null);

        
        ResponseEntity<String> response = exceptionHandler.handleAllExceptions(ex);

        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Error interno del servidor"));
    }


    @Test
    @DisplayName("ApiErrorResponse debe crearse correctamente con todos los campos")
    void apiErrorResponse_DebeCrearseCorrectamente() {
        
        GlobalExceptionHandler.ApiErrorResponse errorResponse =
                new GlobalExceptionHandler.ApiErrorResponse(
                        "TestError",
                        "Mensaje de prueba",
                        "Detalle del error",
                        400
                );

        
        assertNotNull(errorResponse);
        assertEquals("TestError", errorResponse.getError());
        assertEquals("Mensaje de prueba", errorResponse.getMessage());
        assertEquals("Detalle del error", errorResponse.getDetail());
        assertEquals(400, errorResponse.getStatus());
    }

    @Test
    @DisplayName("ApiErrorResponse debe permitir modificar campos con setters")
    void apiErrorResponse_SettersDebeFuncionar() {
       
        GlobalExceptionHandler.ApiErrorResponse errorResponse =
                new GlobalExceptionHandler.ApiErrorResponse(
                        "Error1", "Message1", "Detail1", 400
                );

        
        errorResponse.setError("Error2");
        errorResponse.setMessage("Message2");
        errorResponse.setDetail("Detail2");
        errorResponse.setStatus(500);

        
        assertEquals("Error2", errorResponse.getError());
        assertEquals("Message2", errorResponse.getMessage());
        assertEquals("Detail2", errorResponse.getDetail());
        assertEquals(500, errorResponse.getStatus());
    }

    @Test
    @DisplayName("Debe verificar que el handler está anotado correctamente")
    void debeVerificarAnotacionRestControllerAdvice() {
        
        assertTrue(exceptionHandler.getClass().isAnnotationPresent(
                org.springframework.web.bind.annotation.RestControllerAdvice.class
        ));
    }

    @Test
    @DisplayName("Debe manejar múltiples errores de validación en diferentes campos")
    void handleValidationExceptions_MultiplesErroresDiferentesCampos() {
       
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("persona", "nombre", "Nombre requerido"));
        fieldErrors.add(new FieldError("persona", "email", "Email inválido"));
        fieldErrors.add(new FieldError("persona", "numeroIdentificacion", "Número requerido"));

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        
        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);

        
        assertEquals(3, response.getBody().size());
        assertTrue(response.getBody().containsKey("nombre"));
        assertTrue(response.getBody().containsKey("email"));
        assertTrue(response.getBody().containsKey("numeroIdentificacion"));
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException con causa raíz válida")
    void handleDataIntegrityViolation_ConCausaRaizValida() {
       
        DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
        Throwable rootCause = new RuntimeException("UNIQUE constraint failed");

        when(ex.getMessage()).thenReturn("Statement execution failed");
        when(ex.getRootCause()).thenReturn(rootCause);

        
        ResponseEntity<GlobalExceptionHandler.ApiErrorResponse> response =
                exceptionHandler.handleDataIntegrityViolation(ex);

        
        assertNotNull(response.getBody());
        assertEquals("DataIntegrityViolation", response.getBody().getError());
        assertEquals("Violación de integridad de datos", response.getBody().getMessage());
        assertTrue(response.getBody().getDetail().contains("UNIQUE constraint failed"));
        assertEquals(409, response.getBody().getStatus());
    }
}
