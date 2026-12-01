package com.prueba.solicitudes.requests.infrastructure.common.mapper;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.MedicationEntity;

@Component
public class MedicationEntityMapper {

    public Medication toDomain(MedicationEntity entity) {
        return new Medication(entity.getId(), entity.getNombre(), entity.isEsPos());
    }
}
