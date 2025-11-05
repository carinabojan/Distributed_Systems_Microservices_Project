package com.example.demo.handler;

import com.example.demo.handler.exceptions.ExceptionHandlerResponseDTO;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    // 400 – @Valid pe body (DTO-uri)
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<String> details = new ArrayList<>();
        for (ObjectError err : ex.getBindingResult().getAllErrors()) {
            if (err instanceof FieldError fe) {
                details.add(fe.getField() + ": " + fe.getDefaultMessage());
            } else {
                details.add(err.getObjectName() + ": " + err.getDefaultMessage());
            }
        }

        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        var body = new ExceptionHandlerResponseDTO(
                "Validation",
                httpStatus.getReasonPhrase(),
                httpStatus.value(),
                MethodArgumentNotValidException.class.getSimpleName(),
                details,
                request.getDescription(false)
        );
        return handleExceptionInternal(ex, body, headers, httpStatus, request);
    }

    // 400 – @Validated pe @RequestParam/@PathVariable
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {

        var details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();

        var status = HttpStatus.BAD_REQUEST;
        var body = new ExceptionHandlerResponseDTO(
                "Validation",
                status.getReasonPhrase(),
                status.value(),
                ex.getClass().getSimpleName(),
                details,
                request.getDescription(false)
        );
        return new ResponseEntity<>(body, status);
    }

    // 400 – binding (ex. query/form)
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Object> handleBindException(BindException ex, WebRequest request) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();
        var status = HttpStatus.BAD_REQUEST;
        var body = new ExceptionHandlerResponseDTO(
                "Validation",
                status.getReasonPhrase(),
                status.value(),
                BindException.class.getSimpleName(),
                details,
                request.getDescription(false)
        );
        return new ResponseEntity<>(body, status);
    }

    // 400 – JSON/body invalid
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        var body = new ExceptionHandlerResponseDTO(
                "Request",
                httpStatus.getReasonPhrase(),
                httpStatus.value(),
                HttpMessageNotReadableException.class.getSimpleName(),
                List.of(ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage()),
                request.getDescription(false)
        );
        return handleExceptionInternal(ex, body, headers, httpStatus, request);
    }

    // 400 – parametru lipsă
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        var body = new ExceptionHandlerResponseDTO(
                "Request",
                httpStatus.getReasonPhrase(),
                httpStatus.value(),
                MissingServletRequestParameterException.class.getSimpleName(),
                List.of(ex.getParameterName() + " is required"),
                request.getDescription(false)
        );
        return handleExceptionInternal(ex, body, headers, httpStatus, request);
    }

    // 400 – tip greșit (ex. UUID invalid)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        var status = HttpStatus.BAD_REQUEST;
        var required = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        var body = new ExceptionHandlerResponseDTO(
                "Request",
                status.getReasonPhrase(),
                status.value(),
                MethodArgumentTypeMismatchException.class.getSimpleName(),
                List.of(ex.getName() + " must be of type " + required),
                request.getDescription(false)
        );
        return new ResponseEntity<>(body, status);
    }

    // 409 – unicități (ex. users.username / users.email)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        var status = HttpStatus.CONFLICT;
        String raw = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        String friendly = "Data integrity violation";
        if (raw != null) {
            if (raw.contains("uk_users_username")) friendly = "Username already used";
            else if (raw.contains("uk_users_email")) friendly = "Email already used";
        }
        var body = new ExceptionHandlerResponseDTO(
                "User",
                status.getReasonPhrase(),
                status.value(),
                DataIntegrityViolationException.class.getSimpleName(),
                List.of(friendly),
                request.getDescription(false)
        );
        return new ResponseEntity<>(body, status);
    }

    // 404 pentru rute inexistente (vezi notă din jos de pagină)
    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(
            NoHandlerFoundException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        HttpStatus httpStatus = HttpStatus.valueOf(status.value());
        var body = new ExceptionHandlerResponseDTO(
                "Routing",
                httpStatus.getReasonPhrase(),
                httpStatus.value(),
                NoHandlerFoundException.class.getSimpleName(),
                List.of(ex.getHttpMethod() + " " + ex.getRequestURL()),
                request.getDescription(false)
        );
        return handleExceptionInternal(ex, body, headers, httpStatus, request);
    }

    // 500 – fallback
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        log.error("Unexpected error", ex);
        var status = HttpStatus.INTERNAL_SERVER_ERROR;
        var body = new ExceptionHandlerResponseDTO(
                "Server",
                status.getReasonPhrase(),
                status.value(),
                ex.getClass().getSimpleName(),
                List.of("An unexpected error occurred"),
                request.getDescription(false)
        );
        return new ResponseEntity<>(body, status);
    }
}
