package com.Proyectochacras.FoodOrganic.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chacras")
public class Chacra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;

    @Column(length = 1500)
    private String descripcion;
    private String ubicacion;

    @Column(name="telefono",nullable = false)
    private String telefono;


    @Lob
    @Column(columnDefinition = "LONGTEXT",name = "imagen_principal",nullable = false)
    private String imagenPrincipal;


    @Enumerated(EnumType.STRING)
    @Column(name = "estado_chacra")
    private EstadoChacra estadoChacra = EstadoChacra.DISPONIBLE;

    @ManyToOne
    @JoinColumn(name = "productor_id")
    @JsonBackReference

    private Productor productor;

    @ManyToMany
    @JoinTable(
            name = "chacra_certificacion",
            joinColumns = @JoinColumn(name = "chacra_id"),
            inverseJoinColumns = @JoinColumn(name = "certificacion_id")
    )
    private List<Certificacion> certificaciones = new ArrayList<>();


    @OneToMany(mappedBy = "chacra", cascade = CascadeType.ALL, orphanRemoval = true)

    private List<Producto> productos = new ArrayList<>();

    public Chacra() {}


    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
    public List<Certificacion> getCertificaciones() { return certificaciones; }
    public void setCertificaciones(List<Certificacion> certificaciones) { this.certificaciones = certificaciones; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTelefono(){
        return telefono;
    }

    public void setTelefono(String telefono){
        this.telefono = telefono;
    }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getImagenPrincipal() { return imagenPrincipal; }
    public void setImagenPrincipal(String imagenPrincipal) { this.imagenPrincipal = imagenPrincipal; }

    public EstadoChacra getEstadoChacra() { return estadoChacra; }
    public void setEstadoChacra(EstadoChacra estadoChacra) { this.estadoChacra = estadoChacra; }

    public Productor getProductor() { return productor; }
    public void setProductor(Productor productor) { this.productor = productor; }
}