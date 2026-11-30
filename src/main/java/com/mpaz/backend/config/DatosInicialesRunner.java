package com.mpaz.backend.config;

import com.mpaz.backend.service.DatosInicialesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatosInicialesRunner implements ApplicationRunner {

    private final DatosInicialesService datosInicialesService;

    @Override
    public void run(ApplicationArguments args) {
        datosInicialesService.inicializar().ifPresent(codigo ->
                log.info("Código de demostración para EST-004: {} (vigente 30 minutos, un solo uso)",
                        codigo));
    }
}
