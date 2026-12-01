package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.prueba.solicitudes.requests.domain.exceptions.AuthenticationFailedException;
import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.requests.domain.exceptions.ResourceNotFoundException;
import com.prueba.solicitudes.requests.domain.models.common.PageResult;
import com.prueba.solicitudes.requests.domain.models.request.MedicationRequest;
import com.prueba.solicitudes.requests.domain.ports.outbound.RequestPersistencePort;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.MedicationEntity;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.RequestEntity;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.repository.MedicationJpaRepository;
import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.repository.RequestJpaRepository;
import com.prueba.solicitudes.requests.infrastructure.common.mapper.RequestEntityMapper;

@Component
public class RequestPersistenceAdapter implements RequestPersistencePort {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "creadoEn").and(Sort.by(Sort.Direction.DESC, "id"));

    private final RequestJpaRepository requests;
    private final MedicationJpaRepository medications;
    private final RequestEntityMapper mapper;

    public RequestPersistenceAdapter(RequestJpaRepository requests, MedicationJpaRepository medications,
            RequestEntityMapper mapper) {
        this.requests = requests;
        this.medications = medications;
        this.mapper = mapper;
    }

    @Override
    public MedicationRequest save(MedicationRequest request) {
        MedicationEntity medication = medications.findById(request.medicationId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.MEDICATION_NOT_FOUND));
        try {
            return mapper.toDomain(requests.saveAndFlush(mapper.toEntity(request, medication)));
        } catch (DataIntegrityViolationException ex) {
            // The medication was just verified, so the remaining constraint is the FK to auth.usuarios:
            // the token is validly signed but its user no longer exists.
            throw new AuthenticationFailedException(ErrorCodes.AUTH_TOKEN_INVALID);
        }
    }

    @Override
    public PageResult<MedicationRequest> findByUser(Long userId, int page, int size) {
        Page<RequestEntity> result = requests.findByUser(userId, PageRequest.of(page, size, NEWEST_FIRST));
        return new PageResult<>(result.getContent().stream().map(mapper::toDomain).toList(), result.getNumber(),
                result.getSize(), result.getTotalElements(), result.getTotalPages());
    }
}
