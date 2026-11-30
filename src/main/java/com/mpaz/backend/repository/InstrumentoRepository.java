package com.mpaz.backend.repository;

import com.mpaz.backend.entity.EstadoInstrumento;
import com.mpaz.backend.entity.Instrumento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InstrumentoRepository extends JpaRepository<Instrumento, Long> {

    @EntityGraph(attributePaths = "preguntas")
    List<Instrumento> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "preguntas")
    List<Instrumento> findByEstadoOrderByNombreAsc(EstadoInstrumento estado);

    Optional<Instrumento> findFirstByNombre(String nombre);

    /**
     * Hibernate no permite cargar dos colecciones {@code List} con un solo join
     * ({@code MultipleBagFetchException}). Se carga la bolsa de opciones en la consulta
     * y las preguntas se inicializan de forma perezosa dentro de la transacción del
     * servicio, conservando el orden de {@code @OrderBy}.
     */
    @EntityGraph(attributePaths = "opciones")
    @Query("select i from Instrumento i where i.id = :id")
    Optional<Instrumento> findDetalleById(@Param("id") Long id);
}
