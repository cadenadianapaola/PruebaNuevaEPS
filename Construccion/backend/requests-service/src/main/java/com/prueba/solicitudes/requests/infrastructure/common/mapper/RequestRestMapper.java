package com.prueba.solicitudes.requests.infrastructure.common.mapper;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.domain.models.request.CreateRequestCommand;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.CreateRequestRequest;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.MedicationResponse;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.PageResponse;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.RequestResponse;

@Component
public class RequestRestMapper {

    public CreateRequestCommand toCommand(Long userId, CreateRequestRequest request) {
        return new CreateRequestCommand(userId, request.medicamentoId(), request.numeroOrden(), request.direccion(),
                request.telefono(), request.correoElectronico());
    }

    public MedicationResponse toResponse(Medication medication) {
        return new MedicationResponse(medication.id(), medication.name(), medication.pos());
    }

    public RequestResponse toResponse(MedicationRequest request) {
        return new RequestResponse(request.id(), request.medicationId(), request.medicationName(), request.nonPos(),
                request.orderNumber(), request.address(), request.phone(), request.contactEmail(), request.status(),
                request.createdAt());
    }

    public PageResponse<RequestResponse> toResponse(PageResult<MedicationRequest> page) {
        return new PageResponse<>(page.content().stream().map(this::toResponse).toList(), page.page(), page.size(),
                page.totalElements(), page.totalPages());
    }
}
