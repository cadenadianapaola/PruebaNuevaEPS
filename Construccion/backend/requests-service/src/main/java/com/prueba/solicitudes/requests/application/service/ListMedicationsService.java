package com.prueba.solicitudes.requests.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.domain.ports.inbound.ListMedicationsUseCase;
import com.prueba.solicitudes.requests.domain.ports.outbound.MedicationPersistencePort;

@Service
public class ListMedicationsService implements ListMedicationsUseCase {

    private final MedicationPersistencePort medications;

    public ListMedicationsService(MedicationPersistencePort medications) {
        this.medications = medications;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Medication> listActive() {
        return medications.findAllActive();
    }
}
