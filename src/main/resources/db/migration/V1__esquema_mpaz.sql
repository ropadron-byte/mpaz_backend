-- -----------------------------------------------------
-- MPAZ PsicoEvalúa · Esquema inicial
-- Base de datos ficticia para el MVP académico.
-- -----------------------------------------------------

CREATE TABLE usuario (
    id_usuario BIGINT AUTO_INCREMENT NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL,
    nombre_visible VARCHAR(120) NOT NULL,
    hash_contrasena VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en DATETIME NOT NULL,
    CONSTRAINT usuario_PK PRIMARY KEY (id_usuario),
    CONSTRAINT usuario_nombre_usuario_UQ UNIQUE (nombre_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE estudiante (
    id_estudiante VARCHAR(10) NOT NULL,
    curso VARCHAR(20) NOT NULL,
    CONSTRAINT estudiante_PK PRIMARY KEY (id_estudiante)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE instrumento (
    id_instrumento BIGINT AUTO_INCREMENT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    nivel_edad VARCHAR(100) NOT NULL,
    minutos INT NOT NULL,
    escala_texto VARCHAR(150) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    instrucciones TEXT NOT NULL,
    permite_puntaje BOOLEAN NOT NULL DEFAULT FALSE,
    regla_descripcion VARCHAR(500) NULL,
    creado_por BIGINT NULL,
    creado_en DATETIME NOT NULL,
    actualizado_en DATETIME NOT NULL,
    CONSTRAINT instrumento_PK PRIMARY KEY (id_instrumento),
    CONSTRAINT instrumento_minutos_CHK CHECK (minutos >= 1),
    CONSTRAINT instrumento_estado_CHK CHECK (estado IN ('DISPONIBLE', 'PENDIENTE_AUTORIZACION', 'NO_DISPONIBLE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE opcion_instrumento (
    id_opcion BIGINT AUTO_INCREMENT NOT NULL,
    instrumento_id BIGINT NOT NULL,
    orden INT NOT NULL,
    texto VARCHAR(100) NOT NULL,
    puntos INT NOT NULL DEFAULT 0,
    CONSTRAINT opcion_instrumento_PK PRIMARY KEY (id_opcion),
    CONSTRAINT opcion_instrumento_orden_UQ UNIQUE (instrumento_id, orden),
    CONSTRAINT opcion_instrumento_puntos_CHK CHECK (puntos >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pregunta (
    id_pregunta BIGINT AUTO_INCREMENT NOT NULL,
    instrumento_id BIGINT NOT NULL,
    orden INT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    CONSTRAINT pregunta_PK PRIMARY KEY (id_pregunta),
    CONSTRAINT pregunta_orden_UQ UNIQUE (instrumento_id, orden),
    CONSTRAINT pregunta_orden_CHK CHECK (orden >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE aplicacion (
    id_aplicacion BIGINT AUTO_INCREMENT NOT NULL,
    instrumento_id BIGINT NOT NULL,
    estudiante_id VARCHAR(10) NOT NULL,
    codigo_hash CHAR(64) NOT NULL,
    codigo_prefijo CHAR(4) NOT NULL,
    creada_en DATETIME NOT NULL,
    vence_en DATETIME NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    estado VARCHAR(30) NOT NULL,
    inicio DATETIME NULL,
    fin DATETIME NULL,
    puntaje_obtenido INT NULL,
    puntaje_maximo INT NULL,
    CONSTRAINT aplicacion_PK PRIMARY KEY (id_aplicacion),
    CONSTRAINT aplicacion_codigo_UQ UNIQUE (codigo_hash),
    CONSTRAINT aplicacion_estado_CHK CHECK (estado IN ('PENDIENTE', 'EN_DESARROLLO', 'FINALIZADA', 'REVISADA')),
    CONSTRAINT aplicacion_puntaje_obtenido_CHK CHECK (puntaje_obtenido IS NULL OR puntaje_obtenido >= 0),
    CONSTRAINT aplicacion_puntaje_maximo_CHK CHECK (puntaje_maximo IS NULL OR puntaje_maximo >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE respuesta (
    id_respuesta BIGINT AUTO_INCREMENT NOT NULL,
    aplicacion_id BIGINT NOT NULL,
    pregunta_id BIGINT NOT NULL,
    opcion_index INT NOT NULL,
    respondida_en DATETIME NOT NULL,
    CONSTRAINT respuesta_PK PRIMARY KEY (id_respuesta),
    CONSTRAINT respuesta_aplicacion_pregunta_UQ UNIQUE (aplicacion_id, pregunta_id),
    CONSTRAINT respuesta_opcion_CHK CHECK (opcion_index >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE observacion (
    id_observacion BIGINT AUTO_INCREMENT NOT NULL,
    aplicacion_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    creada_en DATETIME NOT NULL,
    CONSTRAINT observacion_PK PRIMARY KEY (id_observacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE auditoria (
    id_auditoria BIGINT AUTO_INCREMENT NOT NULL,
    usuario_id BIGINT NULL,
    aplicacion_id BIGINT NULL,
    accion VARCHAR(50) NOT NULL,
    detalle VARCHAR(500) NULL,
    creada_en DATETIME NOT NULL,
    CONSTRAINT auditoria_PK PRIMARY KEY (id_auditoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Claves foráneas e índices
-- -----------------------------------------------------

ALTER TABLE instrumento
    ADD CONSTRAINT instrumento_usuario_FK FOREIGN KEY (creado_por)
    REFERENCES usuario (id_usuario) ON DELETE SET NULL;

ALTER TABLE opcion_instrumento
    ADD CONSTRAINT opcion_instrumento_FK FOREIGN KEY (instrumento_id)
    REFERENCES instrumento (id_instrumento) ON DELETE CASCADE;

ALTER TABLE pregunta
    ADD CONSTRAINT pregunta_instrumento_FK FOREIGN KEY (instrumento_id)
    REFERENCES instrumento (id_instrumento) ON DELETE CASCADE;

ALTER TABLE aplicacion
    ADD CONSTRAINT aplicacion_instrumento_FK FOREIGN KEY (instrumento_id)
    REFERENCES instrumento (id_instrumento) ON DELETE RESTRICT;

ALTER TABLE aplicacion
    ADD CONSTRAINT aplicacion_estudiante_FK FOREIGN KEY (estudiante_id)
    REFERENCES estudiante (id_estudiante) ON DELETE RESTRICT;

ALTER TABLE respuesta
    ADD CONSTRAINT respuesta_aplicacion_FK FOREIGN KEY (aplicacion_id)
    REFERENCES aplicacion (id_aplicacion) ON DELETE CASCADE;

ALTER TABLE respuesta
    ADD CONSTRAINT respuesta_pregunta_FK FOREIGN KEY (pregunta_id)
    REFERENCES pregunta (id_pregunta) ON DELETE RESTRICT;

ALTER TABLE observacion
    ADD CONSTRAINT observacion_aplicacion_FK FOREIGN KEY (aplicacion_id)
    REFERENCES aplicacion (id_aplicacion) ON DELETE CASCADE;

ALTER TABLE observacion
    ADD CONSTRAINT observacion_usuario_FK FOREIGN KEY (usuario_id)
    REFERENCES usuario (id_usuario) ON DELETE RESTRICT;

ALTER TABLE auditoria
    ADD CONSTRAINT auditoria_usuario_FK FOREIGN KEY (usuario_id)
    REFERENCES usuario (id_usuario) ON DELETE SET NULL;

ALTER TABLE auditoria
    ADD CONSTRAINT auditoria_aplicacion_FK FOREIGN KEY (aplicacion_id)
    REFERENCES aplicacion (id_aplicacion) ON DELETE SET NULL;

CREATE INDEX aplicacion_estado_IDX ON aplicacion (estado);
CREATE INDEX aplicacion_estudiante_IDX ON aplicacion (estudiante_id);
CREATE INDEX aplicacion_creada_en_IDX ON aplicacion (creada_en);
CREATE INDEX respuesta_aplicacion_IDX ON respuesta (aplicacion_id);
CREATE INDEX observacion_aplicacion_IDX ON observacion (aplicacion_id);
CREATE INDEX auditoria_creada_en_IDX ON auditoria (creada_en);
