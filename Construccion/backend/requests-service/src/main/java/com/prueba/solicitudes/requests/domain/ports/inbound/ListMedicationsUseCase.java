package com.prueba.solicitudes.requests.domain.ports.inbound;

import java.util.List;

import com.prueba.solicitudes.requests.domain.models.medication.Medication;

public interface ListMedicationsUseCase {

    List<Medication> listActive();
}
