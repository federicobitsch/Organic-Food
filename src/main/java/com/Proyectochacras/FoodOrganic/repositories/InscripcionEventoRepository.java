package com.Proyectochacras.FoodOrganic.repositories;

import com.Proyectochacras.FoodOrganic.models.InscripcionEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscripcionEventoRepository extends JpaRepository<InscripcionEvento, Long> {
    List<InscripcionEvento> findByEventoId(Long eventoId);

    // cuenta cuántos productores están inscriptos en el evento
    long countByEventoId(Long eventoId);

    boolean existsByEventoIdAndProductorId(Long eventoId, Long productorId);
}
