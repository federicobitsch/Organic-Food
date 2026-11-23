package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.HistorialAuditoria;
import com.Proyectochacras.FoodOrganic.repositories.HistorialAuditoriaRepository;
import com.Proyectochacras.FoodOrganic.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HistorialAuditoriaService {

    @Autowired
    private HistorialAuditoriaRepository auditoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public void registrarAccion(String accion, String detalle, String entidad, Long entidadId, String emailUsuario) {
        HistorialAuditoria registro = new HistorialAuditoria();
        registro.setAccion(accion);
        registro.setDetalle(detalle);
        registro.setEntidad(entidad);
        registro.setEntidadId(entidadId);

        // Buscamos el ID del usuario responsable
        if (emailUsuario != null) {
            usuarioRepository.findByEmail(emailUsuario).ifPresent(usuario -> {
                registro.setUsuarioId(usuario.getId());
            });
        }

        auditoriaRepository.save(registro);
    }
}