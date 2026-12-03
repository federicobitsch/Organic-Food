package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.EstadoChacra;
import com.Proyectochacras.FoodOrganic.models.Productor;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.service.ChacraService;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ProductorController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ChacraService chacraService;

    @GetMapping("/mi-chacra/editar")
    public String formularioEditarChacra(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());

        if (usuario.getProductor() == null || usuario.getProductor().getChacras() == null || usuario.getProductor().getChacras().isEmpty()) {
            return "redirect:/publicaciones";
        }

        Productor productor = usuario.getProductor();
        Chacra miChacra = productor.getChacras().get(0);

        model.addAttribute("chacra", miChacra);

        return "editar-chacra";
    }

    @PostMapping("/mi-chacra/actualizar")
    public String actualizarMiChacra(
            @RequestParam String nombre,
            @RequestParam String ubicacion,
            @RequestParam String telefono,
            @RequestParam String descripcion,
            @RequestParam EstadoChacra estadoChacra,
            @RequestParam(required = false) String imagenBase64,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        Chacra miChacra = usuario.getProductor().getChacras().get(0);

        Chacra datosActualizados = new Chacra();
        datosActualizados.setNombre(nombre.trim());
        datosActualizados.setUbicacion(ubicacion.trim());
        datosActualizados.setTelefono(telefono.replaceAll("[\\s\\-()]", ""));
        datosActualizados.setDescripcion(descripcion.trim());
        datosActualizados.setEstadoChacra(estadoChacra);

        if (imagenBase64 != null && !imagenBase64.isBlank()) {
            datosActualizados.setImagenPrincipal(imagenBase64);
        }

        chacraService.modificarChacraConAuditoria(miChacra.getId(), datosActualizados, principal.getName());

        redirectAttributes.addFlashAttribute("mensajeExito", "¡Los datos de tu chacra '" + datosActualizados.getNombre() + "' se actualizaron correctamente!");

        return "redirect:/productor/productos";
    }
}