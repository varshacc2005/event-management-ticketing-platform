package com.varsha.eventmanagementticketingplatform.exception;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.varsha.eventmanagementticketingplatform.exception.handler.ApiErrorResponse;
import com.varsha.eventmanagementticketingplatform.exception.handler.GlobalExceptionHandler;
import com.varsha.eventmanagementticketingplatform.exception.handler.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void authenticationExceptionReturns401WithGenericMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        ResponseEntity<ApiErrorResponse> response = handler.handleAuthentication(
                new BadCredentialsException("Bad credentials"), request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().status());
        assertEquals("Invalid email or password", response.getBody().message());
        assertEquals("/api/auth/login", response.getBody().path());
    }

    @Test
    void unexpectedExceptionReturns500AndLogsStackTrace() {
        Logger logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
            RuntimeException boom = new RuntimeException("Simulated DB failure");

            ResponseEntity<ApiErrorResponse> response = handler.handleUnexpected(boom, request);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(500, response.getBody().status());
            assertEquals("An unexpected server error occurred", response.getBody().message());

            assertEquals(1, appender.list.size());
            ILoggingEvent event = appender.list.get(0);
            assertEquals(Level.ERROR, event.getLevel());
            assertTrue(event.getFormattedMessage().contains("/api/auth/login"));
            assertNotNull(event.getThrowableProxy());
            assertEquals("Simulated DB failure", event.getThrowableProxy().getMessage());
        } finally {
            logger.detachAppender(appender);
        }
    }

    @Test
    void existingHandlersRemainUnchanged() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/test");

        assertEquals(HttpStatus.BAD_REQUEST,
                handler.handleBadRequest(new IllegalArgumentException("bad"), request).getStatusCode());
        assertEquals(HttpStatus.CONFLICT,
                handler.handleConflict(new IllegalStateException("conflict"), request).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                handler.handleForbidden(new AccessDeniedException("denied"), request).getStatusCode());

        ProblemDetail notFound = handler.handleNotFound(new ResourceNotFoundException("missing"), request);
        assertEquals(HttpStatus.NOT_FOUND.value(), notFound.getStatus());
    }
}
