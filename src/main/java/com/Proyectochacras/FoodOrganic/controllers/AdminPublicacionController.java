package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.service.ChacraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/admin/publicaciones")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminPublicacionController {

    @Autowired
    private ChacraService chacraService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("publicaciones", chacraService.obtenerTodasLasChacras());
        return "admin/admin-publicaciones";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("publicacion", chacraService.obtenerPorId(id));
        return "admin/editar-publicacion";
    }

    @PostMapping("/editar/{id}")
    public String guardarEdicion(@PathVariable Long id,
                                 @ModelAttribute Chacra chacra,
                                 Principal principal) {

        // Obtenemos el correo del administrador autenticado
        String emailAdmin = (principal != null) ? principal.getName() : "Sistema";

        chacraService.modificarChacraConAuditoria(id, chacra, emailAdmin);

        return "redirect:/admin/publicaciones";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        chacraService.eliminarChacra(id);
        return "redirect:/admin/publicaciones";
    }

    @GetMapping("/pausar/{id}")
    public String pausarPublicacion(@PathVariable Long id, Principal principal) {
        String emailAdmin = (principal != null) ? principal.getName() : "Sistema";
        chacraService.pausarChacra(id, emailAdmin);
        return "redirect:/admin/publicaciones";
    }
}