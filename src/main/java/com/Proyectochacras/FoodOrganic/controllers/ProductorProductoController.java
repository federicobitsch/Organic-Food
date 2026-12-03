package com.Proyectochacras.FoodOrganic.controllers;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.Producto;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.service.ProductoService;
import com.Proyectochacras.FoodOrganic.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/productor/productos")
public class ProductorProductoController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public String gestionarProductos(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());

        if (usuario.getProductor() == null || usuario.getProductor().getChacras() == null || usuario.getProductor().getChacras().isEmpty()) {
            return "redirect:/publicaciones";
        }

        Chacra miChacra = usuario.getProductor().getChacras().get(0);

        model.addAttribute("chacra", miChacra);
        model.addAttribute("miChacra", miChacra);
        model.addAttribute("productos", productoService.listarProductosActivosPorChacra(miChacra.getId()));
        model.addAttribute("nuevoProducto", new Producto());

        return "productor";
    }

    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute Producto producto, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        Chacra miChacra = usuario.getProductor().getChacras().get(0);

        productoService.guardarProducto(producto, miChacra, principal.getName());

        return "redirect:/productor/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        productoService.eliminarProducto(id, principal.getName());
        return "redirect:/productor/productos";
    }
}