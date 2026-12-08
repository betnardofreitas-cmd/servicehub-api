package com.servicehub.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tratamento global de erros. Toda resposta de erro sai como application/problem+json (RFC 9457).
 *
 * Lição da fase 2: o handler genérico de Exception, sugerido pela IA, engolia o
 * AccessDeniedException lançado pelo @PreAuthorize e devolvia 500 em vez de 403.
 * Por isso há handlers específicos para 401 e 403 ANTES do genérico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex) {
        return build(Problems.of(HttpStatus.NOT_FOUND, "not-found", "Recurso não encontrado", ex.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleEmailConflict(EmailAlreadyExistsException ex) {
        return build(Problems.of(HttpStatus.CONFLICT, "email-already-exists", "E-mail já cadastrado", ex.getMessage()));
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ResponseEntity<ProblemDetail> handleBusinessConflict(BusinessConflictException ex) {
        return build(Problems.of(HttpStatus.CONFLICT, "conflict", "Conflito com o estado atual", ex.getMessage()));
    }

    @ExceptionHandler(InvalidTransitionException.class)
    public ResponseEntity<ProblemDetail> handleInvalidTransition(InvalidTransitionException ex) {
        return build(Problems.of(HttpStatus.CONFLICT, "invalid-transition", "Transição de status inválida", ex.getMessage()));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRequest(InvalidRequestException ex) {
        return build(Problems.of(HttpStatus.BAD_REQUEST, "bad-request", "Requisição inválida", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> details.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail problem = Problems.of(HttpStatus.BAD_REQUEST, "validation-error",
                "Dados inválidos", "Existem campos inválidos na requisição.");
        problem.setProperty("details", details);
        return build(problem);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ProblemDetail> handleUnreadable(Exception ex) {
        return build(Problems.of(HttpStatus.BAD_REQUEST, "malformed-request", "Requisição malformada",
                "Corpo, parâmetro ou valor de enum inválido."));
    }

    /** Login com credenciais erradas (BadCredentialsException). Mensagem genérica: não revela se o e-mail existe. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException ex) {
        return build(Problems.of(HttpStatus.UNAUTHORIZED, "unauthorized", "Não autenticado", "E-mail ou senha inválidos."));
    }

    /** @PreAuthorize negado ou usuário que não participa da ordem. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return build(Problems.of(HttpStatus.FORBIDDEN, "forbidden", "Acesso negado",
                "Seu perfil não tem permissão para este recurso."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        // Exceções do próprio Spring MVC (404 de rota inexistente, 405, 415...) mantêm seu status original
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
            return build(Problems.of(status, "http-" + status.value(), status.getReasonPhrase(), ex.getMessage()));
        }
        log.error("Erro inesperado", ex);
        return build(Problems.of(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Erro interno",
                "Erro interno inesperado."));
    }

    private ResponseEntity<ProblemDetail> build(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
