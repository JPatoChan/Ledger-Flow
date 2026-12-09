package com.ledgerflow.unit;

import com.ledgerflow.exception.GlobalExceptionHandler;
import com.ledgerflow.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import com.ledgerflow.exception.ErrorResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for exception handling
 */
class ExceptionHandlingTests {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void validationExceptionHandlerReturnsCorrectStatus() {
        ValidationException ex = new ValidationException("Test validation error");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/test");
        ServletWebRequest webRequest = new ServletWebRequest(request);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, webRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Test validation error", response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerIncludesTimestamp() {
        ValidationException ex = new ValidationException("Test error");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/test");
        ServletWebRequest webRequest = new ServletWebRequest(request);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

}
