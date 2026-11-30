package com.mpaz.backend.service;

import com.mpaz.backend.dto.EstudianteResponse;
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
    public List<EstudianteResponse> listar() {
        return estudianteRepository.findAllByOrderByIdAsc().stream()
                .map(DtoMapper::estudiante)
                .toList();
    }
}
