package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Blog;
import com.Proyectochacras.FoodOrganic.models.EstadoEvento;
import com.Proyectochacras.FoodOrganic.models.Evento;
import com.Proyectochacras.FoodOrganic.repositories.EventoRepository;
import com.Proyectochacras.FoodOrganic.service.BlogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/eventos")
public class AdminEventoController {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private BlogService blogService;


    @GetMapping("/nuevo")
    public String nuevoEvento(Model model) {

        model.addAttribute(
                "blogs",
                blogService.listarActivos()
        );

        return "admin/eventos/nuevo";
    }


    @PostMapping("/crear")
    public String crearEvento(
            @RequestParam Long blogId,

            @RequestParam
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            LocalDateTime fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            LocalDateTime fechaFin,

            @RequestParam
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            LocalDateTime fechaLimiteInscripcion,

            @RequestParam String ubicacion,

            @RequestParam Integer cupoMaximo,

            RedirectAttributes redirectAttributes) {

        try {

            Blog blog = blogService.obtenerPorId(blogId);

            if (eventoRepository.existsByBlogId(blogId)) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Esta publicación ya tiene un evento asociado."
                );

                return "redirect:/admin/eventos/nuevo";
            }

            if (fechaLimiteInscripcion.isAfter(fechaInicio)) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "La fecha límite debe ser anterior al inicio de la feria."
                );

                return "redirect:/admin/eventos/nuevo";
            }

            if (fechaFin != null &&
                    fechaFin.isBefore(fechaInicio)) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "La fecha de finalización no puede ser anterior al inicio."
                );

                return "redirect:/admin/eventos/nuevo";
            }

            if (cupoMaximo <= 0) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "El cupo debe ser mayor a cero."
                );

                return "redirect:/admin/eventos/nuevo";
            }

            Evento evento = new Evento();

            evento.setBlog(blog);
            evento.setFechaInicio(fechaInicio);
            evento.setFechaFin(fechaFin);
            evento.setFechaLimiteInscripcion(fechaLimiteInscripcion);
            evento.setUbicacion(ubicacion);
            evento.setCupoMaximo(cupoMaximo);

            evento.setEstado(
                    EstadoEvento.INSCRIPCION_ABIERTA
            );

            eventoRepository.save(evento);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Feria creada correctamente."
            );

            return "redirect:/blog/" + blogId;

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/admin/eventos/nuevo";
        }
    }
}