package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Certificacion;
import com.Proyectochacras.FoodOrganic.service.CertificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/certificaciones") // Solo accesible por Admin según tu SecurityConfig
public class AdminCertificacionController {

    @Autowired
    private CertificacionService certificacionService;

    // Mostrar la pantalla con la lista y el formulario
    @GetMapping
    public String listarCertificaciones(Model model) {
        model.addAttribute("certificaciones", certificacionService.listarTodas());
        model.addAttribute("nuevaCertificacion", new Certificacion());
        return "admin/certificaciones"; // Va a buscar el archivo certificaciones.html en la carpeta admin
    }

    // Guardar una nueva certificación desde el formulario
    @PostMapping("/guardar")
    public String guardarCertificacion(@ModelAttribute Certificacion certificacion) {
        certificacionService.guardar(certificacion);
        return "redirect:/admin/certificaciones"; // Recarga la página limpia
    }

    // Eliminar
    @GetMapping("/eliminar/{id}")
    public String eliminarCertificacion(@PathVariable Long id) {
        certificacionService.eliminar(id);
        return "redirect:/admin/certificaciones";
    }
}