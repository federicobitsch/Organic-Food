package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.Certificacion;
import com.Proyectochacras.FoodOrganic.repositories.CertificacionRepository;
import com.Proyectochacras.FoodOrganic.repositories.ChacraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificacionService {

    @Autowired
    private CertificacionRepository certificacionRepository;

    public List<Certificacion> listarTodas() {
        return certificacionRepository.findAll();
    }

    public Certificacion guardar(Certificacion certificacion) {
        // Acá a futuro podemos agregar una regla para que no repita el nombre
        return certificacionRepository.save(certificacion);
    }

    public void eliminar(Long id) {
        certificacionRepository.deleteById(id);
    }
}