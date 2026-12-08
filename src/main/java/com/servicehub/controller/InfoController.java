package com.servicehub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/info")
@Tag(name = "Info", description = "Identificação e saúde da API (público)")
public class InfoController {

    @Value("${app.info.team:ServiceHub}")
    private String team;

    @Value("${app.info.version:3.0.0}")
    private String version;

    @GetMapping
    @Operation(summary = "Status da API", description = "Retorna status OK, nome, versão e equipe.")
    public Map<String, Object> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "OK");
        body.put("name", "ServiceHub API");
        body.put("version", version);
        body.put("team", team);
        body.put("repository", "https://github.com/betnardofreitas-cmd/servicehub-api");
        body.put("timestamp", OffsetDateTime.now().toString());
        return body;
    }
}
