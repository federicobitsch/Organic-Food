package com.Proyectochacras.FoodOrganic.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        String titulo = "Error de Sistema";
        String mensaje = "Ocurrió un problema inesperado. Por favor, intenta nuevamente más tarde.";

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());

            if (statusCode == 404) {
                titulo = "Página no encontrada (Error 404)";
                mensaje = "La ruta que intentas buscar no existe o fue movida en la plataforma Organic Food.";
            } else if (statusCode == 403) {
                titulo = "Acceso Denegado (Error 403)";
                mensaje = "No cuentas con los permisos de administrador o productor para visualizar esta sección.";
            } else if (statusCode == 500) {
                titulo = "Fallo del Servidor (Error 500)";
                mensaje = "El sistema experimentó un error procesando tu solicitud. Nuestro equipo técnico ha sido notificado.";
            }
        }

        model.addAttribute("titulo", titulo);
        model.addAttribute("mensaje", mensaje);

        return "error";
    }
}