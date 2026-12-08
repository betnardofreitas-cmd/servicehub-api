package com.servicehub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.time.OffsetDateTime;

/**
 * Fábrica de respostas de erro no padrão ProblemDetail (RFC 9457).
 * O campo "type" identifica o problema por um slug estável (ex.: .../problems/forbidden).
 */
public final class Problems {

    public static final String BASE_TYPE = "https://servicehub.com/problems/";

    private Problems() {}

    public static ProblemDetail of(HttpStatus status, String slug, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(BASE_TYPE + slug));
        problem.setTitle(title);
        problem.setProperty("timestamp", OffsetDateTime.now().toString());
        return problem;
    }
}
