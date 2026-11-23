package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.repositories.HistorialAuditoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/auditoria")
public class AdminAuditoriaController {

    @Autowired
    private HistorialAuditoriaRepository auditoriaRepository;

    // Muestra la vista con todos los movimientos ordenados del más nuevo al más viejo
    @GetMapping
    public String verHistorial(Model model) {
        model.addAttribute("registros", auditoriaRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha")));
        return "admin/auditoria";
    }
}