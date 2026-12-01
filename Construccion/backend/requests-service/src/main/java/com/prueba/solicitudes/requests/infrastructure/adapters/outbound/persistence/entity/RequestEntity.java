package com.prueba.solicitudes.requests.infrastructure.adapters.outbound.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitudes")
public class RequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicamento_id", nullable = false, updatable = false)
    private MedicationEntity medicamento;

    @Column(name = "es_no_pos", nullable = false, updatable = false)
    private boolean esNoPos;

    @Column(name = "numero_orden", length = 50)
    private String numeroOrden;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 15)
    private String telefono;

    @Column(name = "correo_electronico", length = 150)
    private String correoElectronico;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected RequestEntity() {
    }

    public RequestEntity(Long usuarioId, MedicationEntity medicamento, boolean esNoPos, String numeroOrden,
            String direccion, String telefono, String correoElectronico, String estado) {
        this.usuarioId = usuarioId;
        this.medicamento = medicamento;
        this.esNoPos = esNoPos;
        this.numeroOrden = numeroOrden;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correoElectronico = correoElectronico;
        this.estado = estado;
    }

    @PrePersist
    void onCreate() {
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public MedicationEntity getMedicamento() {
        return medicamento;
    }

    public boolean isEsNoPos() {
        return esNoPos;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getEstado() {
        return estado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
