package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

    @ControllerAdvice
    public class GlobalUsuarioAdvice {

        @Autowired
        private UsuarioService usuarioService;

        @ModelAttribute
        public void agregarUsuarioGlobal(Model model, Principal principal) {
            if (principal != null && !model.containsAttribute("usuario")) {
                Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
                model.addAttribute("usuario", usuario);
            }
        }
    }