package com.servicehub.model;

import java.util.Map;
import java.util.Set;

/**
 * Máquina de estados da ordem de serviço.
 * PENDING -> ACCEPTED | REJECTED | CANCELLED
 * ACCEPTED -> IN_PROGRESS | CANCELLED
 * IN_PROGRESS -> COMPLETED
 * COMPLETED, REJECTED e CANCELLED são estados finais.
 */
public enum RequestStatus {
    PENDING,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    REJECTED,
    CANCELLED;

    private static final Map<RequestStatus, Set<RequestStatus>> ALLOWED = Map.of(
            PENDING, Set.of(ACCEPTED, REJECTED, CANCELLED),
            ACCEPTED, Set.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, Set.of(COMPLETED),
            COMPLETED, Set.of(),
            REJECTED, Set.of(),
            CANCELLED, Set.of());

    public boolean canTransitionTo(RequestStatus target) {
        return ALLOWED.get(this).contains(target);
    }
}
