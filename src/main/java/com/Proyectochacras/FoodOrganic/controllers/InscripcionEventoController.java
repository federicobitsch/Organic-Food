package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.service.InscripcionEventoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/eventos")
public class InscripcionEventoController {

    @Autowired
    private InscripcionEventoService inscripcionEventoService;


    @PostMapping("/inscribirse/{blogId}")
    public String inscribirse(
            @PathVariable Long blogId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            String email = principal.getName();

            inscripcionEventoService
                    .inscribirProductor(email, blogId);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Inscripción realizada correctamente"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/blog";
    }
}