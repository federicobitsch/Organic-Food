package com.Proyectochacras.FoodOrganic.models;

import jakarta.persistence.*;

@Entity
@Table(name = "certificacion")
public class Certificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreCert;

    @Column(nullable = false)
    private String entidadEmisora;

    public Certificacion() {
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreCert() { return nombreCert; }
    public void setNombreCert(String nombreCert) { this.nombreCert = nombreCert; }

    public String getEntidadEmisora() { return entidadEmisora; }
    public void setEntidadEmisora(String entidadEmisora) { this.entidadEmisora = entidadEmisora; }
}