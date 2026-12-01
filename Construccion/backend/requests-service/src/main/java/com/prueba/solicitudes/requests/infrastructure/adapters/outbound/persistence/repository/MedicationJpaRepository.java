package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.MedicationEntity;

public interface MedicationJpaRepository extends JpaRepository<MedicationEntity, Long> {

    List<MedicationEntity> findByActivoTrueOrderByNombreAsc();

    Optional<MedicationEntity> findByIdAndActivoTrue(Long id);
}
