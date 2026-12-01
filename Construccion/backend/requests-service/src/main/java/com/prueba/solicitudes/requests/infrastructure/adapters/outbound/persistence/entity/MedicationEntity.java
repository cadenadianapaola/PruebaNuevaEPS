package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "medicamentos")
public class MedicationEntity {

    @Id
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "es_pos", nullable = false)
    private boolean esPos;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    protected MedicationEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isEsPos() {
        return esPos;
    }

    public boolean isActivo() {
        return activo;
    }
}
