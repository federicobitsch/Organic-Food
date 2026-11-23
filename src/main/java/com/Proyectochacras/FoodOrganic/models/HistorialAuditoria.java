package com.Proyectochacras.FoodOrganic.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_auditoria")
public class HistorialAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String accion; // Ej: "CREACION", "MODIFICACION", "ELIMINACION"

    @Column(nullable = false, length = 500)
    private String detalle; // Ej: "El usuario Federico eliminó la chacra La Perla"

    @Column(nullable = false)
    private String entidad; // Nombre de la tabla afectada: "Chacras", "Blog", etc.

    @Column(name = "entidad_id")
    private Long entidadId; // El ID del registro modificado

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "usuario_id")
    private Long usuarioId; // Quién ejecutó la acción

    @PrePersist
    protected void onCreate() {
        this.fecha = LocalDateTime.now();
    }

    public HistorialAuditoria() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public Long getEntidadId() { return entidadId; }
    public void setEntidadId(Long entidadId) { this.entidadId = entidadId; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}