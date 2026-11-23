package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.Evento;
import com.Proyectochacras.FoodOrganic.models.InscripcionEvento;
import com.Proyectochacras.FoodOrganic.models.Productor;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.repositories.EventoRepository;
import com.Proyectochacras.FoodOrganic.repositories.InscripcionEventoRepository;
import com.Proyectochacras.FoodOrganic.repositories.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventoService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private InscripcionEventoRepository inscripcionRepository;

    public List<Evento> listarEventos() {
        return eventoRepository.findAll();
    }

    public Evento obtenerEventoPorId(Long id) {
        return eventoRepository.findById(id).orElse(null);
    }

    public List<InscripcionEvento> listarInscriptosPorEvento(Long eventoId) {
        return inscripcionRepository.findByEventoId(eventoId);
    }

    @Transactional
    public void inscribirProductorAEvento(Long eventoId, String emailUsuario) throws Exception {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new Exception("Usuario no encontrado en el sistema."));

        Productor productor = usuario.getProductor();
        if (productor == null) {
            throw new Exception("Debe tener una chacra registrada para poder solicitar un stand en ferias.");
        }

        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new Exception("La feria solicitada no existe."));

        boolean yaInscripto = inscripcionRepository.findByEventoId(eventoId).stream()
                .anyMatch(inscripcion -> inscripcion.getProductor().getId().equals(productor.getId()));

        if (yaInscripto) {
            throw new Exception("Su chacra ya cuenta con un stand confirmado para este evento.");
        }

        InscripcionEvento nuevaInscripcion = new InscripcionEvento();
        nuevaInscripcion.setEvento(evento);
        nuevaInscripcion.setProductor(productor);

        inscripcionRepository.save(nuevaInscripcion);
    }

    public void guardarEvento(Evento evento, String emailUsuario) {

        // 1. Primero guardamos la feria en la base de datos real
        Evento eventoGuardado = eventoRepository.save(evento);

        // 2. Inmediatamente después, disparamos la trazabilidad
        auditoriaService.registrarAccion(
                "CREACION",
                "El administrador agendó la feria: " + eventoGuardado.getBlog().getTitulo(),
                "Evento", // Nombre real de la tabla/módulo
                eventoGuardado.getId(),
                emailUsuario
        );
    }

    public Evento obtenerPorBlogId(Long blogId) {
        return eventoRepository.findByBlogId(blogId).orElse(null);
    }
}