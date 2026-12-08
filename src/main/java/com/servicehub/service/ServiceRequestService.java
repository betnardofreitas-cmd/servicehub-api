package com.servicehub.service;

import com.servicehub.dto.ServiceRequestCreate;
import com.servicehub.dto.ServiceRequestResponse;
import com.servicehub.exception.InvalidRequestException;
import com.servicehub.exception.InvalidTransitionException;
import com.servicehub.exception.ResourceNotFoundException;
import com.servicehub.model.AppUser;
import com.servicehub.model.RequestStatus;
import com.servicehub.model.Role;
import com.servicehub.model.ServiceOffering;
import com.servicehub.model.ServiceRequest;
import com.servicehub.repository.ServiceOfferingRepository;
import com.servicehub.repository.ServiceRequestRepository;
import com.servicehub.security.CurrentUserService;
import com.servicehub.util.InputSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/** Ordens de serviço: criação pelo cliente e mudança de status conforme a máquina de estados. */
@Service
public class ServiceRequestService {

    private final ServiceRequestRepository repository;
    private final ServiceOfferingRepository serviceRepository;
    private final CurrentUserService currentUser;
    private final InputSanitizer sanitizer;

    public ServiceRequestService(ServiceRequestRepository repository, ServiceOfferingRepository serviceRepository,
                                 CurrentUserService currentUser, InputSanitizer sanitizer) {
        this.repository = repository;
        this.serviceRepository = serviceRepository;
        this.currentUser = currentUser;
        this.sanitizer = sanitizer;
    }

    @Transactional
    public ServiceRequestResponse create(ServiceRequestCreate request) {
        AppUser client = currentUser.get();
        ServiceOffering service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Serviço com ID " + request.serviceId() + " não encontrado"));
        if (!service.isActive()) {
            throw new InvalidRequestException("Este serviço não está mais disponível.");
        }
        ServiceRequest order = new ServiceRequest(service, client, request.scheduledAt(), sanitizer.text(request.notes()));
        return toResponse(repository.save(order));
    }

    /** Lista as ordens do usuário logado: o cliente vê as que contratou; o prestador, as dos seus serviços. */
    @Transactional(readOnly = true)
    public Page<ServiceRequestResponse> listMine(Pageable pageable) {
        AppUser user = currentUser.get();
        Page<ServiceRequest> page = switch (user.getRole()) {
            case CLIENT -> repository.findByClientId(user.getId(), pageable);
            case PROVIDER -> repository.findByServiceProviderId(user.getId(), pageable);
            case ADMIN -> repository.findAll(pageable);
        };
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse findById(Long id) {
        ServiceRequest order = getEntity(id);
        AppUser user = currentUser.get();
        if (user.getRole() != Role.ADMIN && !isClient(order, user) && !isProvider(order, user)) {
            throw new AccessDeniedException("Você não participa desta ordem.");
        }
        return toResponse(order);
    }

    /**
     * Regras:
     * 1) só o cliente ou o prestador da ordem podem mexer nela (403);
     * 2) a transição precisa ser permitida pela máquina de estados (409);
     * 3) ACCEPTED / REJECTED / IN_PROGRESS / COMPLETED são do prestador; CANCELLED é do cliente (403).
     */
    @Transactional
    public ServiceRequestResponse changeStatus(Long id, RequestStatus target) {
        ServiceRequest order = getEntity(id);
        AppUser user = currentUser.get();
        boolean client = isClient(order, user);
        boolean provider = isProvider(order, user);
        if (!client && !provider) {
            throw new AccessDeniedException("Você não participa desta ordem.");
        }
        if (!order.getStatus().canTransitionTo(target)) {
            throw new InvalidTransitionException(
                    "Não é possível mudar a ordem de " + order.getStatus() + " para " + target + ".");
        }
        boolean allowed = target == RequestStatus.CANCELLED ? client : provider;
        if (!allowed) {
            throw new AccessDeniedException("Seu papel nesta ordem não permite esta mudança de status.");
        }
        order.changeStatus(target);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public ServiceRequest getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de serviço com ID " + id + " não encontrada"));
    }

    static boolean isClient(ServiceRequest order, AppUser user) {
        return Objects.equals(order.getClient().getId(), user.getId());
    }

    static boolean isProvider(ServiceRequest order, AppUser user) {
        return Objects.equals(order.getService().getProvider().getId(), user.getId());
    }

    ServiceRequestResponse toResponse(ServiceRequest r) {
        return new ServiceRequestResponse(r.getId(), r.getService().getId(), r.getService().getTitle(),
                r.getClient().getId(), r.getService().getProvider().getId(), r.getScheduledAt(), r.getNotes(),
                r.getTotalPrice(), r.getStatus().name(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
