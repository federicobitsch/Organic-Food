package com.Proyectochacras.FoodOrganic.repositories;

import com.Proyectochacras.FoodOrganic.models.InscripcionEvento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscripcionEventoRepository
        extends JpaRepository<InscripcionEvento, Long> {

    boolean existsByEventoIdAndProductorId(
            Long eventoId,
            Long productorId
    );

    long countByEventoId(Long eventoId);
}