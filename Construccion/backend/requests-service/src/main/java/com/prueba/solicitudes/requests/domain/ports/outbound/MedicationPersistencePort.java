package com.prueba.solicitudes.requests.domain.ports.outbound;

import java.util.List;
import java.util.Optional;

import com.prueba.solicitudes.requests.domain.models.medication.Medication;

public interface MedicationPersistencePort {

    List<Medication> findAllActive();

    Optional<Medication> findActiveById(Long id);
}
