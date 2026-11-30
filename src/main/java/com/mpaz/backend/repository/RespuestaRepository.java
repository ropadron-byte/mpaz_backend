package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Respuesta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {

    @EntityGraph(attributePaths = {"pregunta"})
    List<Respuesta> findByAplicacion_IdOrderByPregunta_OrdenAsc(Long aplicacionId);

    Optional<Respuesta> findByAplicacion_IdAndPregunta_Id(Long aplicacionId, Long preguntaId);

    long countByAplicacion_Id(Long aplicacionId);
}
