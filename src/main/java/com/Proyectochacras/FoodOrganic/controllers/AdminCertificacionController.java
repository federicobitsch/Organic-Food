package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Certificacion;
import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.ChacraCertificacion;
import com.Proyectochacras.FoodOrganic.repositories.CertificacionRepository;
import com.Proyectochacras.FoodOrganic.repositories.ChacraCertificacionRepository;
import com.Proyectochacras.FoodOrganic.repositories.ChacraRepository;
import com.Proyectochacras.FoodOrganic.service.CertificacionService;
import com.Proyectochacras.FoodOrganic.service.HistorialAuditoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin/certificaciones")
public class AdminCertificacionController {

    @Autowired
    private CertificacionService certificacionService;

    @Autowired
    private ChacraRepository chacraRepository;

    @Autowired
    private CertificacionRepository certificacionRepository;

    @Autowired
    private ChacraCertificacionRepository chacraCertificacionRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService;

    @GetMapping
    public String listarCertificaciones(Model model) {
        model.addAttribute("certificaciones", certificacionService.listarTodas());
        model.addAttribute("nuevaCertificacion", new Certificacion());
        model.addAttribute("chacras", chacraRepository.findAll());
        model.addAttribute("asignaciones", chacraCertificacionRepository.findAll()); // <-- Para ver qué chacra tiene cada sello
        return "admin/certificaciones";
    }

    @PostMapping("/guardar")
    public String guardarCertificacion(@ModelAttribute Certificacion certificacion, Principal principal) {
        try {
            certificacionService.guardar(certificacion, principal.getName());
            return "redirect:/admin/certificaciones";
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Fallo al guardar certificación", e);
        }
    }

    // NUEVO: Asignar un sello oficial a una chacra (Cero NULL + Auditoría)
    @PostMapping("/asignar")
    public String asignarCertificadoAChacra(
            @RequestParam Long chacraId,
            @RequestParam Long certificacionId,
            @RequestParam(required = false) String numeroCertificado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVencimiento,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Chacra chacra = chacraRepository.findById(chacraId)
                .orElseThrow(() -> new RuntimeException("Chacra no encontrada"));
        Certificacion cert = certificacionRepository.findById(certificacionId)
                .orElseThrow(() -> new RuntimeException("Certificación no encontrada"));

        if (!chacra.getCertificaciones().contains(cert)) {
            ChacraCertificacion relacion = new ChacraCertificacion();
            relacion.setChacra(chacra);
            relacion.setCertificacion(cert);
            relacion.setFechaOtorgamiento(LocalDate.now());
            relacion.setFechaVencimiento(fechaVencimiento != null ? fechaVencimiento : LocalDate.now().plusYears(1));
            relacion.setNumeroCertificado((numeroCertificado != null && !numeroCertificado.isBlank())
                    ? numeroCertificado
                    : "CERT-" + chacra.getId() + "-" + (System.currentTimeMillis() % 10000));
            relacion.setActivo(true);

            chacraCertificacionRepository.save(relacion);

            String emailAdmin = (principal != null) ? principal.getName() : "admin@admin.com";
            auditoriaService.registrarAccion(
                    "ALTA",
                    "Se otorgó el sello '" + cert.getNombreCert() + "' a la chacra: " + chacra.getNombre(),
                    "ChacraCertificacion",
                    relacion.getId(),
                    emailAdmin
            );

            redirectAttributes.addFlashAttribute("mensajeExito", "Sello '" + cert.getNombreCert() + "' otorgado a " + chacra.getNombre());
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "Esa chacra ya posee ese sello oficial.");
        }

        return "redirect:/admin/certificaciones";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCertificacion(@PathVariable Long id, Principal principal) {
        String emailAdmin = (principal != null) ? principal.getName() : "Sistema";
        certificacionService.eliminarCertificacion(id, emailAdmin);
        return "redirect:/admin/certificaciones";
    }
}