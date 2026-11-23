package com.Proyectochacras.FoodOrganic.models;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "chacra_certificacion",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"chacra_id", "certificacion_id"}
                )
        }
)
public class ChacraCertificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chacra_id", nullable = false)
    private Chacra chacra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "certificacion_id", nullable = false)
    private Certificacion certificacion;

    @Column(nullable = false)
    private LocalDate fechaOtorgamiento;

    private LocalDate fechaVencimiento;

    @Column(length = 100)
    private String numeroCertificado;

    @Column(nullable = false)
    private Boolean activo = true;

    public ChacraCertificacion() {}

    // Getters y setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Chacra getChacra() {
        return chacra;
    }

    public void setChacra(Chacra chacra) {
        this.chacra = chacra;
    }

    public Certificacion getCertificacion() {
        return certificacion;
    }

    public void setCertificacion(Certificacion certificacion) {
        this.certificacion = certificacion;
    }

    public LocalDate getFechaOtorgamiento() {
        return fechaOtorgamiento;
    }

    public void setFechaOtorgamiento(LocalDate fechaOtorgamiento) {
        this.fechaOtorgamiento = fechaOtorgamiento;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getNumeroCertificado() {
        return numeroCertificado;
    }

    public void setNumeroCertificado(String numeroCertificado) {
        this.numeroCertificado = numeroCertificado;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}