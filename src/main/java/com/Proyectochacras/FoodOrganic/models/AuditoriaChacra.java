package com.Proyectochacras.FoodOrganic.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_chacras")
public class AuditoriaChacra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Campos que requiere tu tabla HTML
    private LocalDateTime fecha = LocalDateTime.now();
    private String accion;
    private String entidad;
    private String detalle;
    private String usuarioId;

    // Campos específicos para el historial de chacras (lo que quiere el profe)
    private Long chacraId;
    private String estadoAnterior;
    private String estadoNuevo;

    public AuditoriaChacra() {}

    // Constructor práctico para registrar movimientos rápidamente
    public AuditoriaChacra(String accion, String entidad, String detalle, String usuarioId, Long chacraId, String estadoAnterior, String estadoNuevo) {
        this.fecha = LocalDateTime.now();
        this.accion = accion;
        this.entidad = entidad;
        this.detalle = detalle;
        this.usuarioId = usuarioId;
        this.chacraId = chacraId;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getChacraId() {
        return chacraId;
    }

    public void setChacraId(Long chacraId) {
        this.chacraId = chacraId;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }
}