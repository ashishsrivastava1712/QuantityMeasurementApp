package com.quantitymeasurement.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleMeasurementExceptionReturnsBadRequest() {
        QuantityMeasurementException ex =
                new QuantityMeasurementException("Incompatible measurement types");

        ResponseEntity<Map<String, Object>> response =
                handler.handleMeasurementException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().get("status"));
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Incompatible measurement types", response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void testHandleNotFoundExceptionReturnsNotFound() {
        NoSuchElementException ex =
                new NoSuchElementException("Measurement not found with ID: abc-123");

        ResponseEntity<Map<String, Object>> response =
                handler.handleNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().get("status"));
        assertEquals("Not Found", response.getBody().get("error"));
        assertEquals("Measurement not found with ID: abc-123",
                response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHandleValidationExceptionReturnsFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("conversionRequest", "source.unit",
                        "Measurement unit cannot be empty"),
                new FieldError("conversionRequest", "source.valueFinite",
                        "Measurement value must be finite")
        ));

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().get("status"));
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Request validation failed", response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));

        Map<String, String> validationErrors =
                (Map<String, String>) response.getBody().get("validationErrors");
        assertNotNull(validationErrors);
        assertEquals(2, validationErrors.size());
        assertEquals("Measurement unit cannot be empty",
                validationErrors.get("source.unit"));
        assertEquals("Measurement value must be finite",
                validationErrors.get("source.valueFinite"));
    }

    @Test
    void testHandleGenericExceptionReturnsInternalServerErrorWithoutLeakingDetails() {
        Exception ex = new RuntimeException("Sensitive internal DB error");

        ResponseEntity<Map<String, Object>> response =
                handler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().get("status"));
        assertEquals("Internal Server Error", response.getBody().get("error"));
        assertEquals("An unexpected error occurred", response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}
