package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.Certificacion;
import com.Proyectochacras.FoodOrganic.repositories.CertificacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificacionService {

    @Autowired
    private CertificacionRepository certificacionRepository;

    @Autowired
    private HistorialAuditoriaService auditoriaService; // Inyectamos el servicio de auditoría

    public List<Certificacion> listarTodas() {
        return certificacionRepository.findAll();
    }

    // Guardado con Auditoría
    public Certificacion guardar(Certificacion certificacion, String emailAdmin) {
        Certificacion guardada = certificacionRepository.save(certificacion);

        auditoriaService.registrarAccion(
                "CREACION",
                "Se creó el sello oficial: " + guardada.getNombreCert(),
                "Certificacion",
                guardada.getId(),
                emailAdmin
        );

        return guardada;
    }

    public void eliminarCertificacion(Long id, String emailAdmin) {
        Certificacion certificacion = certificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certificación no encontrada"));

        certificacionRepository.delete(certificacion);

        // Registrar la acción en la auditoría
        auditoriaService.registrarAccion(
                "ELIMINACION",
                "Se eliminó la certificación: " + certificacion.getNombreCert(),
                "Certificacion",
                id,
                emailAdmin != null ? emailAdmin : "Sistema"
        );
    }
}