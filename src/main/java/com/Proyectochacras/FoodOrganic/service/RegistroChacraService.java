package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroChacraService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductorRepository productorRepository;

    @Autowired
    private ChacraRepository chacraRepository;

    @Transactional
    public Chacra registrarChacraYProductor(
            Long usuarioId,
            String nombreChacra,
            String ubicacion,
            String telefono,
            String descripcionChacra) {

        // 1. Buscar al usuario
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado en la base de datos"
                        )
                );

        // 2. El usuario debe tener una Persona asociada
        Persona persona = usuario.getPersona();

        if (persona == null) {
            throw new RuntimeException(
                    "El usuario no tiene datos personales asociados"
            );
        }

        // 3. El teléfono pertenece a Persona
        persona.setTelefono(telefono);

        // No hace falta guardar Persona por separado:
        // está administrada por JPA dentro de esta transacción.

        // 4. Verificar si ya existe perfil Productor
        Productor productor = usuario.getProductor();

        if (productor == null) {

            productor = new Productor();

            // Datos propios del perfil productivo
            productor.setDireccion(ubicacion);

            productor.setDescripcion(
                    "Perfil comercial de: "
                            + persona.getNombreCompleto()
            );

            // Relación Productor <-> Usuario
            productor.setUsuario(usuario);

            productor = productorRepository.save(productor);

            // El usuario pasa a ser PRODUCTOR
            usuario.setProductor(productor);
            usuario.setRole(Rol.PRODUCTOR);

            usuarioRepository.save(usuario);
        }

        // 5. Crear la chacra
        Chacra nuevaChacra = new Chacra();

        nuevaChacra.setNombre(nombreChacra);
        nuevaChacra.setUbicacion(ubicacion);
        nuevaChacra.setDescripcion(descripcionChacra);

        nuevaChacra.setEstadoChacra(
                EstadoChacra.PENDIENTE
        );

        nuevaChacra.setProductor(productor);

        return chacraRepository.save(nuevaChacra);
    }
}