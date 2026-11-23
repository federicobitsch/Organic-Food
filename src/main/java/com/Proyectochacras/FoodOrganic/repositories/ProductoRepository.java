package com.Proyectochacras.FoodOrganic.repositories;


import com.Proyectochacras.FoodOrganic.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByChacraIdAndActivoTrue(Long chacraId);
}