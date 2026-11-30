package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Observacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObservacionRepository extends JpaRepository<Observacion, Long> {

    @EntityGraph(attributePaths = {"usuario"})
    List<Observacion> findByAplicacion_IdOrderByCreadaEnAsc(Long aplicacionId);
}
