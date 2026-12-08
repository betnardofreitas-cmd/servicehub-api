package com.servicehub.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ordem de serviço: o cliente contrata um serviço; o prestador conduz o status até a conclusão. */
@Entity
@Table(name = "service_requests")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceOffering service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private AppUser client;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(length = 500)
    private String notes;

    /** Copiado do preço do serviço no momento da contratação. */
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public ServiceRequest() {}

    public ServiceRequest(ServiceOffering service, AppUser client, LocalDateTime scheduledAt, String notes) {
        this.service = service;
        this.client = client;
        this.scheduledAt = scheduledAt;
        this.notes = notes;
        this.totalPrice = service.getPrice();
    }

    public void changeStatus(RequestStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ServiceOffering getService() { return service; }
    public AppUser getClient() { return client; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public String getNotes() { return notes; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public RequestStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
