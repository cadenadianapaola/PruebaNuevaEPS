package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity.RequestEntity;

public interface RequestJpaRepository extends JpaRepository<RequestEntity, Long> {

    @Query(value = "select s from RequestEntity s join fetch s.medicamento where s.usuarioId = :userId",
            countQuery = "select count(s) from RequestEntity s where s.usuarioId = :userId")
    Page<RequestEntity> findByUser(@Param("userId") Long userId, Pageable pageable);
}
