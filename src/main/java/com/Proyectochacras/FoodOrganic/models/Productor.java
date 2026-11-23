package com.Proyectochacras.FoodOrganic.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productores")
public class Productor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "productor", fetch = FetchType.LAZY)
    @JsonIgnore
    private Usuario usuario;

    @OneToMany(
            mappedBy = "productor",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )

    private List<Chacra> chacras = new ArrayList<>();

    @Column(nullable = false, length = 1000)
    private String descripcion = "";

    @Column(nullable = false, length = 255)
    private String direccion = "";

    public Productor() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<Chacra> getChacras() {
        return chacras;
    }

    public void setChacras(List<Chacra> chacras) {
        this.chacras = chacras;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /*
     * No crea una columna.
     * Obtiene el nombre desde Persona.
     */
    @Transient
    public String getNombreCompleto() {

        if (usuario == null || usuario.getPersona() == null) {
            return "";
        }

        return usuario.getPersona().getNombreCompleto();
    }

    /*
     * No crea una columna.
     * Obtiene el teléfono desde Persona.
     */
    @Transient
    public String getTelefono() {

        if (usuario == null || usuario.getPersona() == null) {
            return "";
        }

        return usuario.getPersona().getTelefono();
    }
}