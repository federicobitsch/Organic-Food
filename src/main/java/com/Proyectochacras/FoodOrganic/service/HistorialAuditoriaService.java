package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.HistorialAuditoria;
import com.Proyectochacras.FoodOrganic.models.Usuario;
import com.Proyectochacras.FoodOrganic.repositories.HistorialAuditoriaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HistorialAuditoriaService {

    @Autowired
    private HistorialAuditoriaRepository historialAuditoriaRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void registrar(
            Usuario usuario,
            String accion,
            String entidad,
            Long entidadId,
            Object valoresAntes,
            Object valoresNuevos) {

        try {

            HistorialAuditoria registro = new HistorialAuditoria();

            registro.setUsuario(usuario);
            registro.setAccion(accion);
            registro.setEntidad(entidad);
            registro.setEntidadId(entidadId);

            String antes = valoresAntes != null
                    ? objectMapper.writeValueAsString(valoresAntes)
                    : "{}";

            String nuevos = valoresNuevos != null
                    ? objectMapper.writeValueAsString(valoresNuevos)
                    : "{}";

            String detalle =
                    "ANTES: " + antes
                            + " | DESPUES: " + nuevos;

            registro.setDetalle(detalle);

            historialAuditoriaRepository.save(registro);

        } catch (Exception e) {

            System.out.println(
                    "Error al registrar historial: "
                            + e.getMessage()
            );
        }
    }
}