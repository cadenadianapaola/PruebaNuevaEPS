package com.prueba.solicitudes.requests.domain.ports.inbound;

import com.prueba.solicitudes.requests.domain.models.request.CreateRequestCommand;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;

public interface CreateRequestUseCase {

    MedicationRequest create(CreateRequestCommand command);
}
