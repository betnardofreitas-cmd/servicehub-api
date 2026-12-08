package com.servicehub.exception;

/** Mudança de status de ordem não permitida pela máquina de estados (ex.: COMPLETED -> PENDING). Gera 409. */
public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(String message) {
        super(message);
    }
}
