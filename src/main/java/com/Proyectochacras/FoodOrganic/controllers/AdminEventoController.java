package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Blog;
import com.Proyectochacras.FoodOrganic.models.EstadoEvento;
import com.Proyectochacras.FoodOrganic.models.Evento;
import com.Proyectochacras.FoodOrganic.models.InscripcionEvento;
import com.Proyectochacras.FoodOrganic.repositories.EventoRepository;
import com.Proyectochacras.FoodOrganic.repositories.InscripcionEventoRepository;
import com.Proyectochacras.FoodOrganic.service.BlogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin/eventos")
public class AdminEventoController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private InscripcionEventoRepository inscripcionEventoRepository;


    @Autowired
    private BlogService blogService;

    // 1. LISTAR TODAS LAS FERIAS
    @GetMapping
    public String listarEventosAdmin(Model model) {
        model.addAttribute("ferias", eventoRepository.findAll());
        return "admin/eventos/eventos"; // Ajusta según la ruta exacta de tu archivo principal de listado
    }

    // 2. FORMULARIO NUEVO EVENTO
    @GetMapping("/nuevo")
    public String nuevoEvento(Model model) {
        model.addAttribute("blogs", blogService.listarActivos());
        return "admin/eventos/nuevo";
    }

    // 3. PROCESAR CREACIÓN
    @PostMapping("/crear")
    public String crearEvento(
            @RequestParam Long blogId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaFin,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaLimiteInscripcion,
            @RequestParam String ubicacion,
            @RequestParam Integer cupoMaximo,
            RedirectAttributes redirectAttributes) {

        try {
            Blog blog = blogService.obtenerPorId(blogId);


            if (eventoRepository.existsByBlogId(blogId)) {
                redirectAttributes.addFlashAttribute("error", "Esta publicación ya tiene un evento asociado.");
                return "redirect:/admin/eventos/nuevo";
            }

            if (fechaLimiteInscripcion.isAfter(fechaInicio)) {
                redirectAttributes.addFlashAttribute("error", "La fecha límite debe ser anterior al inicio de la feria.");
                return "redirect:/admin/eventos/nuevo";
            }

            if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
                redirectAttributes.addFlashAttribute("error", "La fecha de finalización no puede ser anterior al inicio.");
                return "redirect:/admin/eventos/nuevo";
            }

            if (cupoMaximo <= 0) {
                redirectAttributes.addFlashAttribute("error", "El cupo debe ser mayor a cero.");
                return "redirect:/admin/eventos/nuevo";
            }



            Evento evento = new Evento();
            evento.setBlog(blog);
            evento.setTitulo(blog.getTitulo());
            evento.setFechaInicio(fechaInicio);
            evento.setFechaLimiteInscripcion(fechaLimiteInscripcion);
            evento.setUbicacion(ubicacion);
            evento.setCupoMaximo(cupoMaximo);
            evento.setEstado(EstadoEvento.INSCRIPCION_ABIERTA);

            if (fechaFin == null) {
                fechaFin = fechaInicio.plusHours(4);
            }
            evento.setFechaFin(fechaFin);

            eventoRepository.save(evento);

            redirectAttributes.addFlashAttribute("mensaje", "Feria creada correctamente.");
            return "redirect:/admin/eventos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/eventos/nuevo";
        }


    }



    @GetMapping("/{id}/inscriptos")
    public String verInscriptos(@PathVariable Long id, Model model) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        // Buscamos directamente con el repositorio para evitar problemas de Lazy Loading en la vista
        List<InscripcionEvento> inscriptos = inscripcionEventoRepository.findByEventoId(id);

        model.addAttribute("evento", evento);
        model.addAttribute("inscriptos", inscriptos);

        return "admin/eventos/evento-inscriptos";
    }
}