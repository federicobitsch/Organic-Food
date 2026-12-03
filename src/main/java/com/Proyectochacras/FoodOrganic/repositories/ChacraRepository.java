package com.Proyectochacras.FoodOrganic.repositories;

import com.Proyectochacras.FoodOrganic.models.Chacra;
import com.Proyectochacras.FoodOrganic.models.EstadoChacra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChacraRepository extends JpaRepository<Chacra, Long> {

    List<Chacra> findByEstadoChacraNot(EstadoChacra estadoChacra);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByProductorId(Long productorId);

    // Obtiene la chacra asociada a un productor
    Optional<Chacra> findFirstByProductorId(Long productorId);
}