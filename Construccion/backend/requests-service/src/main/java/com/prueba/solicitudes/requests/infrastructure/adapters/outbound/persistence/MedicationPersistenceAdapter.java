package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.requests.domain.models.medication.Medication;
import com.prueba.solicitudes.requests.domain.ports.outbound.MedicationPersistencePort;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.repository.MedicationJpaRepository;
import com.prueba.solicitudes.requests.infrastructure.common.mapper.MedicationEntityMapper;

@Component
public class MedicationPersistenceAdapter implements MedicationPersistencePort {

    private final MedicationJpaRepository repository;
    private final MedicationEntityMapper mapper;

    public MedicationPersistenceAdapter(MedicationJpaRepository repository, MedicationEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Medication> findAllActive() {
        return repository.findByActivoTrueOrderByNombreAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Medication> findActiveById(Long id) {
        return repository.findByIdAndActivoTrue(id).map(mapper::toDomain);
    }
}
