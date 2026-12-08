package com.servicehub.service;

import com.servicehub.dto.ReviewRequest;
import com.servicehub.dto.ReviewResponse;
import com.servicehub.exception.BusinessConflictException;
import com.servicehub.exception.ResourceNotFoundException;
import com.servicehub.model.AppUser;
import com.servicehub.model.RequestStatus;
import com.servicehub.model.Review;
import com.servicehub.model.ServiceRequest;
import com.servicehub.repository.ReviewRepository;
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

@Service
public class ReviewService {

    private final ReviewRepository repository;
    private final ServiceRequestRepository requestRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final CurrentUserService currentUser;
    private final InputSanitizer sanitizer;

    public ReviewService(ReviewRepository repository, ServiceRequestRepository requestRepository,
                         ServiceOfferingRepository serviceRepository, CurrentUserService currentUser,
                         InputSanitizer sanitizer) {
        this.repository = repository;
        this.requestRepository = requestRepository;
        this.serviceRepository = serviceRepository;
        this.currentUser = currentUser;
        this.sanitizer = sanitizer;
    }

    /** Só o cliente da ordem avalia (403), só depois de COMPLETED (409) e uma única vez (409). */
    @Transactional
    public ReviewResponse create(Long serviceRequestId, ReviewRequest request) {
        ServiceRequest order = requestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordem de serviço com ID " + serviceRequestId + " não encontrada"));
        AppUser user = currentUser.get();
        if (!Objects.equals(order.getClient().getId(), user.getId())) {
            throw new AccessDeniedException("Só o cliente da ordem pode avaliá-la.");
        }
        if (order.getStatus() != RequestStatus.COMPLETED) {
            throw new BusinessConflictException("Só é possível avaliar uma ordem concluída.");
        }
        if (repository.existsByServiceRequestId(serviceRequestId)) {
            throw new BusinessConflictException("Esta ordem já foi avaliada.");
        }
        Review review = new Review(order, request.rating(), sanitizer.text(request.comment()));
        return toResponse(repository.save(review));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> listByService(Long serviceId, Pageable pageable) {
        if (!serviceRepository.existsById(serviceId)) {
            throw new ResourceNotFoundException("Serviço com ID " + serviceId + " não encontrado");
        }
        return repository.findByServiceId(serviceId, pageable).map(this::toResponse);
    }

    private ReviewResponse toResponse(Review r) {
        return new ReviewResponse(r.getId(), r.getServiceRequest().getId(), r.getService().getId(),
                r.getClient().getId(), r.getClient().getName(), r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
