package com.servicehub.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequestStatusTest {

    @Test
    void caminhoFeliz_pendingAteCompleted() {
        assertThat(RequestStatus.PENDING.canTransitionTo(RequestStatus.ACCEPTED)).isTrue();
        assertThat(RequestStatus.ACCEPTED.canTransitionTo(RequestStatus.IN_PROGRESS)).isTrue();
        assertThat(RequestStatus.IN_PROGRESS.canTransitionTo(RequestStatus.COMPLETED)).isTrue();
    }

    @Test
    void estadosFinais_naoMudamMais() {
        for (RequestStatus target : RequestStatus.values()) {
            assertThat(RequestStatus.COMPLETED.canTransitionTo(target)).isFalse();
            assertThat(RequestStatus.CANCELLED.canTransitionTo(target)).isFalse();
            assertThat(RequestStatus.REJECTED.canTransitionTo(target)).isFalse();
        }
    }

    @Test
    void naoPulaEtapas() {
        assertThat(RequestStatus.PENDING.canTransitionTo(RequestStatus.COMPLETED)).isFalse();
        assertThat(RequestStatus.PENDING.canTransitionTo(RequestStatus.IN_PROGRESS)).isFalse();
        assertThat(RequestStatus.IN_PROGRESS.canTransitionTo(RequestStatus.CANCELLED)).isFalse();
    }
}
