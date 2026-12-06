package com.projeto2.api_ataques.exception;

import com.projeto2.api_ataques.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> tratarStatus(
            ResponseStatusException exception,
            HttpServletRequest request) {
        HttpStatusCode status = exception.getStatusCode();
        String mensagem = exception.getReason() == null
                ? status.toString()
                : exception.getReason();
        return resposta(status, mensagem, request);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ApiError> tratarRequisicaoInvalida(
            Exception exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Dados da requisição inválidos", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> tratarValidacao(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        String mensagem = exception.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining("; "));
        return resposta(HttpStatus.BAD_REQUEST, mensagem, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> tratarMetodoNaoPermitido(
            HttpRequestMethodNotSupportedException exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP não permitido para este endereço", request);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiError> tratarRotaNaoEncontrada(
            Exception exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "Rota não encontrada", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> tratarConflito(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "Os dados entram em conflito com uma regra do banco", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> tratarErroInterno(
            Exception exception,
            HttpServletRequest request) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor", request);
    }

    private ResponseEntity<ApiError> resposta(
            HttpStatusCode status,
            String mensagem,
            HttpServletRequest request) {
        String descricao = HttpStatus.valueOf(status.value()).getReasonPhrase();
        ApiError erro = new ApiError(
                Instant.now(),
                status.value(),
                descricao,
                mensagem,
                request.getRequestURI());
        return ResponseEntity.status(status).body(erro);
    }
}