package com.mpaz.backend.service;

import com.mpaz.backend.dto.EstudianteDetalleResponse;
import com.mpaz.backend.entity.Estudiante;
import com.mpaz.backend.repository.EstudianteRepository;
import com.mpaz.backend.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    @Transactional(readOnly = true)
    public List<EstudianteDetalleResponse> listar(Long cursoId) {
        List<Estudiante> estudiantes = cursoId == null
                ? estudianteRepository.findAllByOrderByIdAsc()
                : estudianteRepository.findAllByCurso_IdOrderByIdAsc(cursoId);
        return estudiantes.stream()
                .map(DtoMapper::estudianteDetalle)
                .toList();
    }
}
