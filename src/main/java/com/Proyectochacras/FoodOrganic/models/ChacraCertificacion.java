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
}