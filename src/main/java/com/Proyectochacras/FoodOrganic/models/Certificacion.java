package com.Proyectochacras.FoodOrganic.models;

import jakarta.persistence.*;

@Entity
@Table(name = "certificacion")
public class Certificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String nombre;

    @Column(name = "entidad_emisora", length = 200)
    private String entidadEmisora;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = true;

    public Certificacion() {}

    // Getters y setters
}