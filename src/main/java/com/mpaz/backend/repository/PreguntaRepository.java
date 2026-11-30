package com.mpaz.backend.repository;

import com.mpaz.backend.entity.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    long countByInstrumento_Id(Long instrumentoId);
}
