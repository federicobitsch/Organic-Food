package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.Producto;
import com.Proyectochacras.FoodOrganic.models.Productor;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.service.CertificacionService;
import com.Proyectochacras.FoodOrganic.service.ProductoService;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class ProductorController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CertificacionService certificacionService;

    @Autowired
    private ProductoService productoService;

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

        // Enviamos todos los atributos que necesita productor.html
        model.addAttribute("chacra", miChacra);
        model.addAttribute("miChacra", miChacra);
        model.addAttribute("productos", productoService.listarProductosActivosPorChacra(miChacra.getId()));
        model.addAttribute("nuevoProducto", new Producto());

        return "productor";
    }
}