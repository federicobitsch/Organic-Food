package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ChacraService {

    @Autowired
    private ChacraRepository chacraRepository;

    @Autowired
    private ProductorRepository productorRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public void crearChacraUsuario(String email, Chacra chacra) throws Exception {

        // 1. Buscamos al usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new Exception("Usuario no encontrado"));

        // 2. Verificamos si ya tiene perfil de productor
        Productor productor = usuario.getProductor();

        // 3. Si todavía no es productor, creamos su perfil
        if (productor == null) {

            productor = new Productor();

            // Estos datos sí pertenecen al perfil productivo
            productor.setDireccion(chacra.getUbicacion());

            String nombreParaMostrar;

            if (usuario.getPersona() != null) {
                nombreParaMostrar = usuario.getPersona().getNombreCompleto();
            } else {
                nombreParaMostrar = usuario.getNombreUsuario();
            }

            productor.setDescripcion(
                    "Perfil comercial de: " + nombreParaMostrar
            );

            // Relación bidireccional
            productor.setUsuario(usuario);

            // Guardamos el productor
            productor = productorRepository.save(productor);

            // Asociamos el productor al usuario
            usuario.setProductor(productor);

            // El usuario pasa a ser PRODUCTOR
            usuario.setRole(Rol.PRODUCTOR);

            usuarioRepository.save(usuario);
        }

        // 4. Asociamos la chacra al productor
        chacra.setProductor(productor);

        // 5. Estado inicial
        if (chacra.getEstadoChacra() == null) {
            chacra.setEstadoChacra(EstadoChacra.DISPONIBLE);
        }

        // 6. Guardamos la chacra
        chacraRepository.save(chacra);
    }

    public List<Chacra> obtenerChacrasActivas() {
        return chacraRepository.findByEstadoChacraNot(EstadoChacra.INACTIVO);
    }

    public List<Chacra> obtenerTodasLasChacras() {
        return chacraRepository.findAll();
    }

    public Chacra obtenerPorId(Long id) {
        return chacraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chacra no encontrada"));
    }

    public Chacra modificarChacra(Long id, Chacra nuevaData) {
        return chacraRepository.findById(id)
                .map(chacra -> {
                    chacra.setNombre(nuevaData.getNombre());
                    chacra.setDescripcion(nuevaData.getDescripcion());
                    chacra.setUbicacion(nuevaData.getUbicacion());
                    chacra.setEstadoChacra(nuevaData.getEstadoChacra());
                    return chacraRepository.save(chacra);
                })
                .orElse(null);
    }

    public boolean eliminarChacra(Long id) {
        return chacraRepository.findById(id)
                .map(chacra -> {
                    chacra.setEstadoChacra(EstadoChacra.INACTIVO);
                    chacraRepository.save(chacra);
                    return true;
                })
                .orElse(false);
    }
}