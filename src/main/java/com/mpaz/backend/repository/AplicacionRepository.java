package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.EstadoAplicacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AplicacionRepository extends JpaRepository<Aplicacion, Long> {

    @EntityGraph(attributePaths = {"instrumento", "estudiante", "estudiante.curso"})
    @Query("select a from Aplicacion a where a.id = :id")
    Optional<Aplicacion> findDetalleById(@Param("id") Long id);

    Optional<Aplicacion> findByCodigoHash(String codigoHash);

    boolean existsByCodigoHash(String codigoHash);

    long countByEstado(EstadoAplicacion estado);

    boolean existsByInstrumento_IdAndEstadoNot(Long instrumentoId, EstadoAplicacion estado);

    Optional<Aplicacion> findFirstByEstudiante_IdAndEstadoOrderByCreadaEnDesc(String estudianteId,
                                                                            EstadoAplicacion estado);

    @Query("""
            select a from Aplicacion a
              join fetch a.instrumento i
              join fetch a.estudiante e
              join fetch e.curso c
            where (:estado is null or a.estado = :estado)
              and (:texto is null
                   or lower(e.id) like lower(concat('%', :texto, '%'))
                   or lower(e.nombre) like lower(concat('%', :texto, '%'))
                   or lower(c.nombre) like lower(concat('%', :texto, '%'))
                   or lower(i.nombre) like lower(concat('%', :texto, '%')))
            order by a.creadaEn desc
            """)
    Page<Aplicacion> buscar(@Param("estado") EstadoAplicacion estado,
                            @Param("texto") String texto,
                            Pageable pageable);
}
