package com.devdelima.cinemaapi.shared.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
public class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Mock
    private HttpServletRequest request;

    @Nested
    @DisplayName("unexpected errors")
    class UnexpectedErrors {
        @Test
        @DisplayName("returns 500 without looking internal details")
        void returns500WithoutLeakingInternalDetails() {
            givenRequest("GET", "/api/movies");

            var body = handler.handleException(new RuntimeException("boom"), request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.status()).isEqualTo(500);
            assertThat(body.message()).isEqualTo("An unexpected error occurred");
            assertThat(body.error()).isEqualTo("Internal Server Error");
            assertThat(body.path()).isEqualTo("/api/movies");
            assertThat(body.errors()).isNull();
        }
    }

    @Nested
    @DisplayName("data integrity violations")
    class DataIntegrityViolations {
        @Test
        @DisplayName("returns 409 with a generic message, without exposing the database error")
        void returns409WithGenericMessage() {
            givenRequest("POST", "/api/movies");
            var body = handler.handleDataIntegrityViolationException(
                    new DataIntegrityViolationException("duplicate key value violates unique constraint"), request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.status()).isEqualTo(HttpStatus.CONFLICT.value());
            assertThat(body.message()).isEqualTo("A record with the same unique value already exists");
            assertThat(body.message()).doesNotContain("duplicate key");
        }
    }

    @Nested
    @DisplayName("invalid arguments")
    class InvalidArguments {
        @Test
        @DisplayName("returns 400 with the exception message")
        void returns400WithTheExceptionMessage() {
            givenRequest("GET", "/api/movies");
            var body = handler.handleIllegalArgumentException(new IllegalArgumentException("Invalid age rating: XYZ"), request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.status()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(body.message()).isEqualTo("Invalid age rating: XYZ");
        }
    }

    private void givenRequest(String method, String uri){
        when(request.getMethod()).thenReturn(method);
        when(request.getRequestURI()).thenReturn(uri);
    }
}
