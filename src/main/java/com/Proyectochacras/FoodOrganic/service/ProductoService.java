package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.HistorialAuditoria;
import com.Proyectochacras.FoodOrganic.models.Producto;
import com.Proyectochacras.FoodOrganic.repositories.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService;

    // Obtener solo los productos activos de una chacra
    public List<Producto> listarProductosActivosPorChacra(Long chacraId) {
        return productoRepository.findByChacraIdAndActivoTrue(chacraId);
    }

    // Guardar un producto y auditar la acción
    public void guardarProducto(Producto producto, Chacra chacra, String emailProductor) {
        producto.setChacra(chacra);
        Producto productoGuardado = productoRepository.save(producto);

        auditoriaService.registrarAccion(
                "CREACION",
                "El productor agregó al catálogo el producto: " + productoGuardado.getNombre(),
                "Producto",
                productoGuardado.getId(),
                emailProductor
        );
    }

    // Eliminación lógica (Soft Delete) para no romper historiales de ventas o registros pasados
    public void eliminarProducto(Long productoId, String emailProductor) {
        productoRepository.findById(productoId).ifPresent(producto -> {
            producto.setActivo(false); // Lo ocultamos, no lo borramos de la base de datos
            productoRepository.save(producto);

            auditoriaService.registrarAccion(
                    "ELIMINACION",
                    "El productor dio de baja el producto: " + producto.getNombre(),
                    "Producto",
                    producto.getId(),
                    emailProductor
            );
        });
    }
}