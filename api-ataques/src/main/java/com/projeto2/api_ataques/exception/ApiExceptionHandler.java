package com.projeto2.api_ataques.exception;

import com.projeto2.api_ataques.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private final MessageSource messageSource;

    public ApiExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> tratarStatus(ResponseStatusException exception, HttpServletRequest request) {
        HttpStatusCode status = exception.getStatusCode();
        return resposta(status, chaveMensagem(status), request);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ApiError> tratarRequisicaoInvalida(Exception exception, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "error.message.badRequest", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> tratarValidacao(MethodArgumentNotValidException exception, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "error.message.validation", request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> tratarMetodoNaoPermitido(
            HttpRequestMethodNotSupportedException exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "error.message.methodNotAllowed", request);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiError> tratarRotaNaoEncontrada(Exception exception, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "error.message.notFound", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> tratarConflito(DataIntegrityViolationException exception, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "error.message.conflict", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> tratarErroInterno(Exception exception, HttpServletRequest request) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "error.message.internal", request);
    }

    private ResponseEntity<ApiError> resposta(HttpStatusCode status, String chaveMensagem, HttpServletRequest request) {
        Locale locale = request.getLocale();
        String mensagem = messageSource.getMessage(chaveMensagem, null, locale);
        String descricao = messageSource.getMessage(chaveErro(status), null, locale);
        ApiError erro = new ApiError(Instant.now(), status.value(), descricao, mensagem, request.getRequestURI());
        return ResponseEntity.status(status).body(erro);
    }

    private String chaveMensagem(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "error.message.badRequest";
            case 404 -> "error.message.notFound";
            case 409 -> "error.message.conflict";
            default -> "error.message.internal";
        };
    }

    private String chaveErro(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "error.label.badRequest";
            case 401 -> "error.label.unauthorized";
            case 403 -> "error.label.forbidden";
            case 404 -> "error.label.notFound";
            case 405 -> "error.label.methodNotAllowed";
            case 409 -> "error.label.conflict";
            default -> "error.label.internal";
        };
    }
}