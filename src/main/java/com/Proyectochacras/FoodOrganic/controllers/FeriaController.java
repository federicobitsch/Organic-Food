package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.service.EventoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/ferias")
public class FeriaController {

    @Autowired
    private EventoService eventoService;

    // Mostrar todas las ferias al público
    @GetMapping
    public String listarFeriasPublicas(Model model) {
        model.addAttribute("ferias", eventoService.listarEventos());
        return "ferias-publico";
    }

    // Procesar la solicitud de inscripción
    @PostMapping("/{id}/inscribirse")
    public String inscribirseAFeria(@PathVariable Long id, Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        try {
            eventoService.inscribirProductorAEvento(id, principal.getName());
            return "redirect:/ferias?exito=true";
        } catch (Exception e) {
            return "redirect:/ferias?error=" + e.getMessage();
        }
    }
}