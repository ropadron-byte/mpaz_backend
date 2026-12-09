package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstudianteRepository extends JpaRepository<Estudiante, String> {

    List<Estudiante> findAllByOrderByIdAsc();

    List<Estudiante> findAllByCurso_IdOrderByIdAsc(Long cursoId);
}
