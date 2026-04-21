package com.pablovallejos.hotel.searches.infrastructure.exception;

import org.springframework.http.converter.HttpMessageNotReadableException;
import java.time.format.DateTimeParseException;

import com.pablovallejos.hotel.searches.domain.exception.AdultRequiredException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidAgeException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    private static final  String TIMESTAMP = "timestamp";


    @ExceptionHandler(AdultRequiredException.class)
    public ProblemDetail handleAdultRequired(final AdultRequiredException ex) {
        log.warn("Excepción de negocio: {}", ex.getMessage());

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                getMessage("error.adult_required.detail"));
        problem.setTitle(getMessage("error.adult_required.title"));
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(final MethodArgumentNotValidException ex) {
        final String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Error de validación: {}", detail);

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle(getMessage("error.validation.title"));
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    @ExceptionHandler(InvalidCheckInDateException.class)
    public ProblemDetail handleInvalidCheckInDate(final InvalidCheckInDateException ex) {
        log.warn("Rango de fechas inválido: {}", ex.getMessage());

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle(getMessage("error.invalid_dates.title"));
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    @ExceptionHandler(InvalidAgeException.class)
    public ProblemDetail handleInvalidAge(final InvalidAgeException ex) {
        log.warn("Edad inválida: {}", ex.getMessage());

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Edad Inv\u00e1lida");
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    @ExceptionHandler(SearchNotFoundException.class)
    public ProblemDetail handleSearchNotFound(final SearchNotFoundException ex) {
        log.warn("Búsqueda no encontrada: {}", ex.getMessage());

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle(getMessage("error.not_found.title"));
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        log.warn("Formato de contenido no soportado: {}", ex.getContentType());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                getMessage("error.unsupported_media.detail"));
        problem.setTitle(getMessage("error.unsupported_media.title"));
        return problem;
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ProblemDetail handleDateTimeParseException(DateTimeParseException ex) {
        log.warn("Error al parsear fecha: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                getMessage("error.invalid_dates.detail"));
        problem.setTitle(getMessage("error.invalid_dates.title"));
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Error en la lectura del mensaje HTTP (JSON mal formado): {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                getMessage("error.json_malformed.detail"));
        problem.setTitle(getMessage("error.json_malformed.title"));
        return problem;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.warn("Falta parámetro requerido: {}", ex.getParameterName());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                String.format("Falta el parámetro obligatorio: '%s' en la petición.", ex.getParameterName()));
        problem.setTitle("Parámetro Requerido Ausente");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(final Exception ex) {
        log.error("Error inesperado", ex);

        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, getMessage("error.internal.detail"));
        problem.setTitle(getMessage("error.internal.title"));
        problem.setProperty(TIMESTAMP, Instant.now());
        return problem;
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, LocaleContextHolder.getLocale());
    }
}
