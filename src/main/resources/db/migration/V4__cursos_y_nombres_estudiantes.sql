-- -----------------------------------------------------
-- MPAZ PsicoEvalúa · Cursos relacionados y datos ficticios ampliados
-- Todos los datos de estudiantes son inventados para la demostración.
-- -----------------------------------------------------

CREATE TABLE curso (
    id_curso BIGINT AUTO_INCREMENT NOT NULL,
    nombre VARCHAR(20) NOT NULL,
    CONSTRAINT curso_PK PRIMARY KEY (id_curso),
    CONSTRAINT curso_nombre_UQ UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO curso (nombre) VALUES
    ('Pre-Kínder A'),
    ('Kínder A'),
    ('Kínder B'),
    ('1.º A'),
    ('1.º B'),
    ('2.º A'),
    ('2.º B'),
    ('3.º A'),
    ('3.º B'),
    ('4.º A'),
    ('4.º B'),
    ('5.º A'),
    ('5.º B'),
    ('6.º A'),
    ('6.º B'),
    ('7.º A'),
    ('7.º B'),
    ('8.º A'),
    ('8.º B');

ALTER TABLE estudiante
    ADD COLUMN nombre VARCHAR(120) NULL AFTER id_estudiante,
    ADD COLUMN rut VARCHAR(12) NULL AFTER nombre,
    ADD COLUMN edad INT NULL AFTER rut,
    ADD COLUMN diagnostico VARCHAR(200) NULL AFTER edad,
    ADD COLUMN antecedente_pie VARCHAR(200) NULL AFTER diagnostico,
    ADD COLUMN curso_id BIGINT NULL AFTER antecedente_pie;

UPDATE estudiante
SET
    nombre = CASE id_estudiante
        WHEN 'EST-001' THEN 'Sofía Contreras'
        WHEN 'EST-002' THEN 'Matías Fuentes'
        WHEN 'EST-003' THEN 'Valentina Rojas'
        WHEN 'EST-004' THEN 'Benjamín Soto'
        WHEN 'EST-005' THEN 'Emilia Torres'
        WHEN 'EST-006' THEN 'Tomás Herrera'
        WHEN 'EST-007' THEN 'Isidora Muñoz'
        WHEN 'EST-008' THEN 'Agustín Silva'
        WHEN 'EST-009' THEN 'Catalina Vega'
        WHEN 'EST-010' THEN 'Vicente Castro'
        WHEN 'EST-011' THEN 'Martina Paredes'
        WHEN 'EST-012' THEN 'Alonso Reyes'
        WHEN 'EST-013' THEN 'Florencia Díaz'
        WHEN 'EST-014' THEN 'Joaquín Morales'
        WHEN 'EST-015' THEN 'Josefa Navarro'
        WHEN 'EST-016' THEN 'Diego Salinas'
        WHEN 'EST-017' THEN 'Antonia Campos'
        WHEN 'EST-018' THEN 'Gabriel Bustos'
        WHEN 'EST-019' THEN 'Constanza Fuentealba'
        WHEN 'EST-020' THEN 'Maximiliano Espinoza'
        ELSE CONCAT('Estudiante ', id_estudiante)
    END,
    rut = CASE id_estudiante
        WHEN 'EST-001' THEN '99.999.990-5'
        WHEN 'EST-002' THEN '99.999.991-3'
        WHEN 'EST-003' THEN '99.999.992-1'
        WHEN 'EST-004' THEN '99.999.993-K'
        WHEN 'EST-005' THEN '99.999.994-8'
        WHEN 'EST-006' THEN '99.999.995-6'
        WHEN 'EST-007' THEN '99.999.996-4'
        WHEN 'EST-008' THEN '99.999.997-2'
        WHEN 'EST-009' THEN '99.999.998-0'
        WHEN 'EST-010' THEN '99.999.999-9'
        WHEN 'EST-011' THEN '99.999.890-9'
        WHEN 'EST-012' THEN '99.999.891-7'
        WHEN 'EST-013' THEN '99.999.892-5'
        WHEN 'EST-014' THEN '99.999.893-3'
        WHEN 'EST-015' THEN '99.999.894-1'
        WHEN 'EST-016' THEN '99.999.895-K'
        WHEN 'EST-017' THEN '99.999.896-8'
        WHEN 'EST-018' THEN '99.999.897-6'
        WHEN 'EST-019' THEN '99.999.898-4'
        WHEN 'EST-020' THEN '99.999.899-2'
        ELSE CONCAT('D-', id_estudiante)
    END,
    edad = CASE id_estudiante
        WHEN 'EST-001' THEN 10
        WHEN 'EST-002' THEN 12
        WHEN 'EST-003' THEN 11
        WHEN 'EST-004' THEN 13
        WHEN 'EST-005' THEN 4
        WHEN 'EST-006' THEN 5
        WHEN 'EST-007' THEN 5
        WHEN 'EST-008' THEN 6
        WHEN 'EST-009' THEN 6
        WHEN 'EST-010' THEN 7
        WHEN 'EST-011' THEN 7
        WHEN 'EST-012' THEN 8
        WHEN 'EST-013' THEN 8
        WHEN 'EST-014' THEN 9
        WHEN 'EST-015' THEN 9
        WHEN 'EST-016' THEN 10
        WHEN 'EST-017' THEN 11
        WHEN 'EST-018' THEN 12
        WHEN 'EST-019' THEN 13
        WHEN 'EST-020' THEN 13
        ELSE 10
    END,
    diagnostico = CASE id_estudiante
        WHEN 'EST-002' THEN 'Dificultad de atención (dato de prueba)'
        WHEN 'EST-004' THEN 'Dificultad en lectoescritura (dato de prueba)'
        WHEN 'EST-007' THEN 'Dificultad en el lenguaje (dato de prueba)'
        WHEN 'EST-011' THEN 'Dificultad de atención (dato de prueba)'
        WHEN 'EST-014' THEN 'Dificultad en lectoescritura (dato de prueba)'
        WHEN 'EST-017' THEN 'Dificultad de atención (dato de prueba)'
        ELSE 'Sin diagnóstico registrado'
    END,
    antecedente_pie = CASE id_estudiante
        WHEN 'EST-002' THEN 'PIE: apoyo en atención (dato de prueba)'
        WHEN 'EST-003' THEN 'PIE: apoyo en lectoescritura (dato de prueba)'
        WHEN 'EST-004' THEN 'PIE: apoyo en lectoescritura (dato de prueba)'
        WHEN 'EST-007' THEN 'PIE: apoyo en lenguaje (dato de prueba)'
        WHEN 'EST-009' THEN 'PIE: apoyo en atención (dato de prueba)'
        WHEN 'EST-011' THEN 'PIE: apoyo en atención (dato de prueba)'
        WHEN 'EST-014' THEN 'PIE: apoyo en lectoescritura (dato de prueba)'
        WHEN 'EST-017' THEN 'PIE: apoyo en atención (dato de prueba)'
        WHEN 'EST-019' THEN 'PIE: apoyo en lectoescritura (dato de prueba)'
        ELSE 'Sin antecedentes PIE'
    END
WHERE id_estudiante LIKE 'EST-%';

-- Cursos adicionales que pudieran existir en una base intervenida manualmente.
INSERT INTO curso (nombre)
SELECT DISTINCT e.curso
FROM estudiante e
WHERE NOT EXISTS (
    SELECT 1 FROM curso c WHERE c.nombre = e.curso
);

UPDATE estudiante e
JOIN curso c ON c.nombre = e.curso
SET e.curso_id = c.id_curso;

ALTER TABLE estudiante
    MODIFY COLUMN nombre VARCHAR(120) NOT NULL,
    MODIFY COLUMN rut VARCHAR(12) NOT NULL,
    MODIFY COLUMN edad INT NOT NULL,
    MODIFY COLUMN curso_id BIGINT NOT NULL;

ALTER TABLE estudiante
    DROP COLUMN curso;

ALTER TABLE estudiante
    ADD CONSTRAINT estudiante_rut_UQ UNIQUE (rut),
    ADD CONSTRAINT estudiante_curso_FK FOREIGN KEY (curso_id)
        REFERENCES curso (id_curso) ON DELETE RESTRICT,
    ADD CONSTRAINT estudiante_edad_CHK CHECK (edad >= 3 AND edad <= 18);

CREATE INDEX estudiante_curso_IDX ON estudiante (curso_id);
