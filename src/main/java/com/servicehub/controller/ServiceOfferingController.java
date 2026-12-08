package com.servicehub.controller;

import com.servicehub.dto.ReviewResponse;
import com.servicehub.dto.ServiceCreateRequest;
import com.servicehub.dto.ServiceResponse;
import com.servicehub.service.ReviewService;
import com.servicehub.service.ServiceOfferingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "Serviços", description = "Catálogo de serviços: publicação (PROVIDER) e consulta pública")
public class ServiceOfferingController {

    private final ServiceOfferingService service;
    private final ReviewService reviewService;

    public ServiceOfferingController(ServiceOfferingService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @PreAuthorize("hasRole('PROVIDER')")
    @PostMapping
    @Operation(summary = "Publicar serviço", description = "Somente PROVIDER. O providerId vem do token.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Serviço publicado"),
            @ApiResponse(responseCode = "400", description = "Campos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sem token"),
            @ApiResponse(responseCode = "403", description = "Usuário não é PROVIDER")
    })
    public ResponseEntity<ServiceResponse> create(@Valid @RequestBody ServiceCreateRequest request) {
        ServiceResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/services/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Listar serviços (público)", description = "Paginado; filtro opcional por categoria.")
    public Page<ServiceResponse> list(@RequestParam(required = false) String category,
                                      @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.list(category, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar serviço por ID (público)")
    public ServiceResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Avaliações do serviço (público)", description = "Paginado, mais recentes primeiro.")
    public Page<ReviewResponse> reviews(@PathVariable Long id,
                                        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.listByService(id, pageable);
    }
}
