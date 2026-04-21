package com.pablovallejos.hotel.searches.infrastructure.exception;

import com.pablovallejos.hotel.searches.domain.exception.AdultRequiredException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidAgeException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private MessageSource messageSource;

    @BeforeEach
    void setUp() {
        messageSource = mock(MessageSource.class);
        exceptionHandler = new GlobalExceptionHandler(messageSource);
    }

    @Test
    @DisplayName("Debe manejar InvalidCheckInDateException con 400 Bad Request")
    void handleInvalidCheckInDate_ShouldReturn400() {
        InvalidCheckInDateException ex = new InvalidCheckInDateException();
        when(messageSource.getMessage(eq("error.invalid_dates.title"), any(), any(Locale.class)))
                .thenReturn("Rango de Fechas Inv\u00e1lido");

        ProblemDetail result = exceptionHandler.handleInvalidCheckInDate(ex);

        assertAll("InvalidCheckInDate response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getTitle()).isEqualTo("Rango de Fechas Inv\u00e1lido"),
            () -> assertThat(result.getProperties()).containsKey("timestamp")
        );
    }

    @Test
    @DisplayName("Debe manejar SearchNotFoundException con 404 Not Found")
    void handleSearchNotFound_ShouldReturn404() {
        SearchNotFoundException ex = new SearchNotFoundException("search-123");
        when(messageSource.getMessage(eq("error.not_found.title"), any(), any(Locale.class)))
                .thenReturn("B\u00fasqueda No Encontrada");

        ProblemDetail result = exceptionHandler.handleSearchNotFound(ex);

        assertAll("SearchNotFound response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value()),
            () -> assertThat(result.getDetail()).contains("search-123"),
            () -> assertThat(result.getTitle()).isEqualTo("B\u00fasqueda No Encontrada")
        );
    }

    @Test
    @DisplayName("Debe manejar excepciones genéricas con 500 Internal Server Error")
    void handleGenericException_ShouldReturn500() {
        Exception ex = new RuntimeException("Error fatal");
        when(messageSource.getMessage(eq("error.internal.title"), any(), any(Locale.class)))
                .thenReturn("Error Interno del Servidor");
        when(messageSource.getMessage(eq("error.internal.detail"), any(), any(Locale.class)))
                .thenReturn("Ha ocurrido un error inesperado.");

        ProblemDetail result = exceptionHandler.handleGenericException(ex);

        assertAll("GenericException response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value()),
            () -> assertThat(result.getTitle()).isEqualTo("Error Interno del Servidor"),
            () -> assertThat(result.getDetail()).isEqualTo("Ha ocurrido un error inesperado.")
        );
    }

    @Test
    @DisplayName("Debe manejar HttpMediaTypeNotSupportedException con 415")
    void handleMediaTypeNotSupported_ShouldReturn415() {
        HttpMediaTypeNotSupportedException ex = mock(HttpMediaTypeNotSupportedException.class);
        when(messageSource.getMessage(eq("error.unsupported_media.title"), any(), any(Locale.class)))
                .thenReturn("Formato No Soportado");

        ProblemDetail result = exceptionHandler.handleHttpMediaTypeNotSupported(ex);

        assertThat(result.getStatus()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
        assertThat(result.getTitle()).isEqualTo("Formato No Soportado");
    }

    @Test
    @DisplayName("Debe manejar MissingServletRequestParameterException con 400")
    void handleMissingParameter_ShouldReturn400() {
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("searchId", "String");

        ProblemDetail result = exceptionHandler.handleMissingServletRequestParameter(ex);

        assertAll("MissingParameter response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getDetail()).contains("'searchId'"),
            () -> assertThat(result.getTitle()).isEqualTo("Par\u00e1metro Requerido Ausente")
        );
    }

    @Test
    @DisplayName("Debe manejar HttpMessageNotReadableException con 400")
    void handleMessageNotReadable_ShouldReturn400() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(messageSource.getMessage(eq("error.json_malformed.title"), any(), any(Locale.class)))
                .thenReturn("JSON Mal Formado");

        ProblemDetail result = exceptionHandler.handleHttpMessageNotReadable(ex);

        assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(result.getTitle()).isEqualTo("JSON Mal Formado");
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentNotValidException con detalle de campos")
    void handleValidationException_ShouldReturn400WithDetails() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("object", "hotelId", "no puede ser nulo");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        when(messageSource.getMessage(eq("error.validation.title"), any(), any(Locale.class)))
                .thenReturn("Error de Validaci\u00f3n");

        ProblemDetail result = exceptionHandler.handleValidationException(ex);

        assertAll("ValidationException response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getDetail()).isEqualTo("hotelId: no puede ser nulo"),
            () -> assertThat(result.getTitle()).isEqualTo("Error de Validaci\u00f3n")
        );
    }

    @Test
    @DisplayName("Debe manejar DateTimeParseException con 400")
    void handleDateTimeParseException_ShouldReturn400() {
        DateTimeParseException ex = new DateTimeParseException("Error", "2026-13-45", 0);
        when(messageSource.getMessage(eq("error.invalid_dates.title"), any(), any(Locale.class)))
                .thenReturn("Rango de Fechas Inv\u00e1lido");

        ProblemDetail result = exceptionHandler.handleDateTimeParseException(ex);

        assertAll("DateTimeParseException response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getTitle()).isEqualTo("Rango de Fechas Inv\u00e1lido")
        );
    }

    @Test
    @DisplayName("Debe manejar AdultRequiredException con 400")
    void handleAdultRequired_ShouldReturn400() {
        AdultRequiredException ex = new AdultRequiredException();
        when(messageSource.getMessage(eq("error.adult_required.title"), any(), any(Locale.class)))
                .thenReturn("Adulto Requerido");
        when(messageSource.getMessage(eq("error.adult_required.detail"), any(), any(Locale.class)))
                .thenReturn("Al menos un hu\u00e9sped debe ser mayor de 18 a\u00f1os.");

        ProblemDetail result = exceptionHandler.handleAdultRequired(ex);

        assertAll("AdultRequired response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getTitle()).isEqualTo("Adulto Requerido"),
            () -> assertThat(result.getDetail()).isEqualTo("Al menos un hu\u00e9sped debe ser mayor de 18 a\u00f1os.")
        );
    }

    @Test
    @DisplayName("Debe manejar InvalidAgeException con 400")
    void handleInvalidAge_ShouldReturn400() {
        InvalidAgeException ex = new InvalidAgeException();

        ProblemDetail result = exceptionHandler.handleInvalidAge(ex);

        assertAll("InvalidAge response",
            () -> assertThat(result.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
            () -> assertThat(result.getTitle()).isEqualTo("Edad Inv\u00e1lida"),
            () -> assertThat(result.getDetail()).isEqualTo("La edad de los viajeros no puede ser negativa.")
        );
    }
}