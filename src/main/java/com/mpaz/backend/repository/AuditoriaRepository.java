package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Auditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    @EntityGraph(attributePaths = {"usuario", "aplicacion"})
    Page<Auditoria> findAllByOrderByCreadaEnDesc(Pageable pageable);
}
