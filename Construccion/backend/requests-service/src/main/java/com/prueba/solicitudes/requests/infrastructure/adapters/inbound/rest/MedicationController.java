package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.solicitudes.requests.domain.ports.inbound.ListMedicationsUseCase;
import com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto.MedicationResponse;
import com.prueba.solicitudes.requests.infrastructure.common.mapper.RequestRestMapper;

@RestController
public class MedicationController {

    private final ListMedicationsUseCase listMedications;
    private final RequestRestMapper mapper;

    public MedicationController(ListMedicationsUseCase listMedications, RequestRestMapper mapper) {
        this.listMedications = listMedications;
        this.mapper = mapper;
    }

    @GetMapping("/medicamentos")
    public ResponseEntity<List<MedicationResponse>> list() {
        return ResponseEntity.ok(listMedications.listActive().stream().map(mapper::toResponse).toList());
    }
}
