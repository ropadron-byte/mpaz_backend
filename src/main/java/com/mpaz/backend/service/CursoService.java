package com.mpaz.backend.service;

import com.mpaz.backend.dto.CursoResponse;
import com.mpaz.backend.repository.CursoRepository;
import com.mpaz.backend.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return cursoRepository.findAllByOrderByIdAsc().stream()
                .map(DtoMapper::curso)
                .toList();
    }
}
