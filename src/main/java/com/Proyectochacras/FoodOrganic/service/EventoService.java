package com.Proyectochacras.FoodOrganic.service;

import com.Proyectochacras.FoodOrganic.models.Evento;
import com.Proyectochacras.FoodOrganic.repositories.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    public Evento obtenerPorBlogId(Long blogId) {
        return eventoRepository.findByBlogId(blogId)
                .orElse(null);
    }
}