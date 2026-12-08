package com.servicehub.controller;

import com.servicehub.dto.ReviewRequest;
import com.servicehub.dto.ReviewResponse;
import com.servicehub.dto.ServiceRequestCreate;
import com.servicehub.dto.ServiceRequestResponse;
import com.servicehub.dto.StatusUpdateRequest;
import com.servicehub.service.ReviewService;
import com.servicehub.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/service-requests")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Ordens de serviço", description = "Contratação (CLIENT), mudança de status e avaliação")
public class ServiceRequestController {

    private final ServiceRequestService service;
    private final ReviewService reviewService;

    public ServiceRequestController(ServiceRequestService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping
    @Operation(summary = "Contratar serviço", description = "Somente CLIENT. A ordem nasce PENDING com o preço do serviço.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ordem criada"),
            @ApiResponse(responseCode = "403", description = "Usuário não é CLIENT"),
            @ApiResponse(responseCode = "404", description = "Serviço inexistente")
    })
    public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreate request) {
        ServiceRequestResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/service-requests/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Minhas ordens", description = "CLIENT vê as que contratou; PROVIDER, as dos seus serviços.")
    public Page<ServiceRequestResponse> listMine(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listMine(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ordem", description = "Somente participantes da ordem (ou ADMIN).")
    public ServiceRequestResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mudar status", description = "Prestador: ACCEPTED, REJECTED, IN_PROGRESS, COMPLETED. Cliente: CANCELLED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "403", description = "Não participa da ordem ou papel não permite"),
            @ApiResponse(responseCode = "409", description = "Transição inválida (ex.: COMPLETED -> PENDING)")
    })
    public ServiceRequestResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.changeStatus(id, request.status());
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Avaliar ordem", description = "Somente o cliente da ordem, depois de COMPLETED, uma vez.")
    public ReviewResponse review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(id, request);
    }
}
