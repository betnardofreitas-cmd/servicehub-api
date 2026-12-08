package com.servicehub.service;

import com.servicehub.dto.ServiceCreateRequest;
import com.servicehub.dto.ServiceResponse;
import com.servicehub.exception.ResourceNotFoundException;
import com.servicehub.model.AppUser;
import com.servicehub.model.ServiceOffering;
import com.servicehub.repository.ServiceOfferingRepository;
import com.servicehub.security.CurrentUserService;
import com.servicehub.util.InputSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class ServiceOfferingService {

    private final ServiceOfferingRepository repository;
    private final CurrentUserService currentUser;
    private final InputSanitizer sanitizer;

    public ServiceOfferingService(ServiceOfferingRepository repository, CurrentUserService currentUser,
                                  InputSanitizer sanitizer) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.sanitizer = sanitizer;
    }

    /** O prestador é sempre o usuário do token. */
    @Transactional
    public ServiceResponse create(ServiceCreateRequest request) {
        AppUser provider = currentUser.get();
        ServiceOffering service = new ServiceOffering(provider,
                sanitizer.text(request.title()),
                sanitizer.text(request.description()),
                request.price(),
                request.category().strip().toUpperCase(Locale.ROOT));
        return toResponse(repository.save(service));
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> list(String category, Pageable pageable) {
        Page<ServiceOffering> page = (category == null || category.isBlank())
                ? repository.findByActiveTrue(pageable)
                : repository.findByActiveTrueAndCategoryIgnoreCase(category.strip(), pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ServiceResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public ServiceOffering getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço com ID " + id + " não encontrado"));
    }

    private ServiceResponse toResponse(ServiceOffering s) {
        return new ServiceResponse(s.getId(), s.getProvider().getId(), s.getProvider().getName(), s.getTitle(),
                s.getDescription(), s.getPrice(), s.getCategory(), s.getCreatedAt());
    }
}
