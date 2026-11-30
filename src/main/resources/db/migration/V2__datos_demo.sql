-- -----------------------------------------------------
-- MPAZ PsicoEvalúa · Datos de demostración
-- Todo es ficticio. No contiene datos reales de estudiantes.
-- El psicólogo y las 4 aplicaciones de ejemplo se crean al arrancar
-- (DatosInicialesService), porque necesitan fechas relativas y hash BCrypt.
-- -----------------------------------------------------

INSERT INTO estudiante (id_estudiante, curso) VALUES
    ('EST-001', '5.º B'),
    ('EST-002', '7.º A'),
    ('EST-003', '6.º A'),
    ('EST-004', '8.º B');

INSERT INTO instrumento
    (id_instrumento, nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    (1, 'Hábitos de estudio (ficticio)', 'Cuestionario educativo', '5.º a 8.º básico', 10,
     'Nunca … Siempre (4 niveles)', 'DISPONIBLE',
     'Lee cada frase y elige la opción que mejor te describa. No hay respuestas buenas ni malas.',
     TRUE,
     'Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.',
     NULL, NOW(), NOW()),
    (2, 'Escala simulada A', 'Escala psicométrica (simulada)', '3.º a 6.º básico', 6,
     'Nunca … Siempre (4 niveles)', 'DISPONIBLE',
     'Marca qué tan seguido te pasa cada frase. Esta escala es inventada para probar la app.',
     TRUE,
     'Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.',
     NULL, NOW(), NOW()),
    (3, 'Prueba estandarizada X', 'Prueba psicométrica (estructura simulada)', 'Referencial', 15,
     'Sin contenido protegido', 'PENDIENTE_AUTORIZACION',
     'Estructura simulada. Requiere autorización institucional y licencia para usarse.',
     FALSE, NULL, NULL, NOW(), NOW()),
    (4, 'Escala simulada B', 'Escala psicométrica (simulada)', 'Referencial', 8,
     'No disponible', 'NO_DISPONIBLE',
     'Instrumento no disponible por el momento.',
     FALSE, NULL, NULL, NOW(), NOW());

-- Escala compartida de los instrumentos 1 y 2
INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (1, 1, 'Nunca', 1),
    (1, 2, 'A veces', 2),
    (1, 3, 'Casi siempre', 3),
    (1, 4, 'Siempre', 4),
    (2, 1, 'Nunca', 1),
    (2, 2, 'A veces', 2),
    (2, 3, 'Casi siempre', 3),
    (2, 4, 'Siempre', 4);

-- Ítems del instrumento 1 (12)
INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (1, 1, 'Reviso mis tareas antes de entregarlas.'),
    (1, 2, 'Estudio en un lugar tranquilo.'),
    (1, 3, 'Repaso mis apuntes antes de una prueba.'),
    (1, 4, 'Organizo mi tiempo para estudiar.'),
    (1, 5, 'Pido ayuda cuando no entiendo algo.'),
    (1, 6, 'Empiezo mis tareas con tiempo.'),
    (1, 7, 'Mantengo ordenados mis útiles y cuadernos.'),
    (1, 8, 'Me concentro durante la clase.'),
    (1, 9, 'Hago un resumen de lo que aprendo.'),
    (1, 10, 'Dejo el celular lejos cuando estudio.'),
    (1, 11, 'Anoto las fechas de mis pruebas.'),
    (1, 12, 'Repaso lo aprendido al terminar de estudiar.');

-- Ítems del instrumento 2 (8)
INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (2, 1, 'Me gusta participar en clases.'),
    (2, 2, 'Trabajo bien con mis compañeros.'),
    (2, 3, 'Me siento a gusto en mi sala.'),
    (2, 4, 'Cuando algo me cuesta, sigo intentando.'),
    (2, 5, 'Escucho con atención a mi profesor o profesora.'),
    (2, 6, 'Termino lo que empiezo.'),
    (2, 7, 'Me gusta aprender cosas nuevas.'),
    (2, 8, 'Respeto los turnos para hablar.');
