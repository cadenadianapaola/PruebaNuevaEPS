package com.prueba.solicitudes.requests.domain.ports.outbound;

import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;

public interface RequestPersistencePort {

    MedicationRequest save(MedicationRequest request);

    /** Requests of one user, newest first; page is zero-based. */
    PageResult<MedicationRequest> findByUser(Long userId, int page, int size);
}
