package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.*;
import com.Proyectochacras.FoodOrganic.repositories.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class InscripcionEventoService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private InscripcionEventoRepository inscripcionEventoRepository;


    @Transactional
    public InscripcionEvento inscribirProductor(
            String email,
            Long blogId) {

        // 1. Buscar usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado")
                );

        // 2. Solamente puede inscribirse un PRODUCTOR
        if (usuario.getRole() != Rol.PRODUCTOR) {
            throw new RuntimeException(
                    "Solo los productores pueden inscribirse a una feria"
            );
        }

        Productor productor = usuario.getProductor();

        if (productor == null) {
            throw new RuntimeException(
                    "El usuario no posee un perfil de productor"
            );
        }

        // 3. Buscar el evento relacionado con el Blog
        Evento evento = eventoRepository.findByBlogId(blogId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Esta publicación no posee un evento asociado"
                        )
                );

        // 4. Verificar estado del evento
        if (evento.getEstado() != EstadoEvento.INSCRIPCION_ABIERTA
                && evento.getEstado() != EstadoEvento.PROGRAMADO) {

            throw new RuntimeException(
                    "Las inscripciones para este evento no están disponibles"
            );
        }

        // 5. Verificar fecha límite
        if (evento.getFechaLimiteInscripcion() != null
                && LocalDateTime.now()
                .isAfter(evento.getFechaLimiteInscripcion())) {

            throw new RuntimeException(
                    "La fecha límite de inscripción ya finalizó"
            );
        }

        // 6. Evitar inscripción duplicada
        boolean yaInscripto =
                inscripcionEventoRepository
                        .existsByEventoIdAndProductorId(
                                evento.getId(),
                                productor.getId()
                        );

        if (yaInscripto) {
            throw new RuntimeException(
                    "Ya estás inscripto en este evento"
            );
        }

        // 7. Verificar cupo
        if (evento.getCupoMaximo() != null) {

            long cantidadInscriptos =
                    inscripcionEventoRepository
                            .countByEventoId(evento.getId());

            if (cantidadInscriptos >= evento.getCupoMaximo()) {
                throw new RuntimeException(
                        "El evento ya alcanzó el cupo máximo"
                );
            }
        }

        // 8. Crear inscripción
        InscripcionEvento inscripcion =
                new InscripcionEvento();


        if (inscripcionEventoRepository.existsByEventoIdAndProductorId(evento.getId(), productor.getId())) {
            throw new RuntimeException(
                    "Ya estas inscripto en este evento"
            );
        }

        inscripcion.setEvento(evento);
        inscripcion.setProductor(productor);

        inscripcion.setEstado(
                EstadoInscripcion.PENDIENTE
        );

        inscripcion.setObservacion("");

        return inscripcionEventoRepository.save(inscripcion);
    }
}