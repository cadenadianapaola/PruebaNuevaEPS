package com.prueba.solicitudes.requests.infrastructure.common.mapper;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.MedicationEntity;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.RequestEntity;

@Component
public class RequestEntityMapper {

    public RequestEntity toEntity(MedicationRequest request, MedicationEntity medication) {
        return new RequestEntity(request.userId(), medication, request.nonPos(), request.orderNumber(),
                request.address(), request.phone(), request.contactEmail(), request.status());
    }

    public MedicationRequest toDomain(RequestEntity entity) {
        MedicationEntity medication = entity.getMedicamento();
        return new MedicationRequest(entity.getId(), entity.getUsuarioId(), medication.getId(),
                medication.getNombre(), entity.isEsNoPos(), entity.getNumeroOrden(), entity.getDireccion(),
                entity.getTelefono(), entity.getCorreoElectronico(), entity.getEstado(), entity.getCreadoEn());
    }
}
