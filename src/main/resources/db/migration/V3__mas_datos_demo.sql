-- -----------------------------------------------------
-- MPAZ PsicoEvalúa · Datos de demostración adicionales
-- Todo es ficticio. No contiene datos reales de estudiantes.
--
-- Agrega estudiantes ficticios (EST-005 a EST-020) e instrumentos de ejemplo con sus
-- alternativas e ítems. No crea aplicaciones, usuarios ni observaciones: eso lo hace
-- DatosInicialesService o el psicólogo desde la aplicación.
--
-- Los instrumentos se insertan sin id fijo (AUTO_INCREMENT) y sus alternativas e ítems
-- usan LAST_INSERT_ID(), para no chocar con instrumentos creados desde la API.
-- -----------------------------------------------------

INSERT INTO estudiante (id_estudiante, curso) VALUES
    ('EST-005', 'Pre-Kínder A'),
    ('EST-006', 'Kínder A'),
    ('EST-007', 'Kínder B'),
    ('EST-008', '1.º A'),
    ('EST-009', '1.º B'),
    ('EST-010', '2.º A'),
    ('EST-011', '2.º B'),
    ('EST-012', '3.º A'),
    ('EST-013', '3.º B'),
    ('EST-014', '4.º A'),
    ('EST-015', '4.º B'),
    ('EST-016', '5.º A'),
    ('EST-017', '6.º B'),
    ('EST-018', '7.º B'),
    ('EST-019', '8.º A'),
    ('EST-020', '8.º A');

-- Convivencia escolar (ficticio) · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Convivencia escolar (ficticio)', 'Cuestionario educativo', '3.º a 8.º básico', 8, 'Nunca … Siempre (4 niveles)', 'DISPONIBLE', 'Lee cada frase y elige la opción que mejor describa cómo eres con tus compañeros. No hay respuestas buenas ni malas.', TRUE, 'Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.', NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'Nunca', 1),
    (@instrumento_id, 2, 'A veces', 2),
    (@instrumento_id, 3, 'Casi siempre', 3),
    (@instrumento_id, 4, 'Siempre', 4);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Saludo a mis compañeros cuando llego a la sala.'),
    (@instrumento_id, 2, 'Ayudo a un compañero cuando lo necesita.'),
    (@instrumento_id, 3, 'Resuelvo los conflictos conversando.'),
    (@instrumento_id, 4, 'Respeto las normas de la sala.'),
    (@instrumento_id, 5, 'Escucho las opiniones de los demás aunque piense distinto.'),
    (@instrumento_id, 6, 'Invito a otros a jugar o a trabajar conmigo.'),
    (@instrumento_id, 7, 'Cuido los materiales y los espacios de la escuela.'),
    (@instrumento_id, 8, 'Pido disculpas cuando me equivoco.'),
    (@instrumento_id, 9, 'Me siento escuchado por mis compañeros.'),
    (@instrumento_id, 10, 'Sé a quién acudir si necesito ayuda en la escuela.');

-- Motivación por aprender (ficticio) · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Motivación por aprender (ficticio)', 'Cuestionario educativo', '5.º a 8.º básico', 10, 'Nunca … Siempre (5 niveles)', 'DISPONIBLE', 'Marca con qué frecuencia te pasa lo que dice cada frase. Responde con sinceridad; no se evalúa con nota.', TRUE, 'Regla simulada: cada opción suma de 1 a 5 puntos y se suman todos los ítems.', NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'Nunca', 1),
    (@instrumento_id, 2, 'Casi nunca', 2),
    (@instrumento_id, 3, 'A veces', 3),
    (@instrumento_id, 4, 'Casi siempre', 4),
    (@instrumento_id, 5, 'Siempre', 5);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Me da curiosidad lo que aprendo en clases.'),
    (@instrumento_id, 2, 'Me gusta hacer preguntas en clases.'),
    (@instrumento_id, 3, 'Me siento orgulloso cuando termino una tarea difícil.'),
    (@instrumento_id, 4, 'Busco más información sobre los temas que me interesan.'),
    (@instrumento_id, 5, 'Me propongo metas para mis estudios.'),
    (@instrumento_id, 6, 'Disfruto trabajar en proyectos.'),
    (@instrumento_id, 7, 'Participo en las actividades de la escuela.'),
    (@instrumento_id, 8, 'Leo por gusto, fuera de las tareas.'),
    (@instrumento_id, 9, 'Intento de nuevo cuando algo no me sale.'),
    (@instrumento_id, 10, 'Comparto lo que aprendo con mi familia.'),
    (@instrumento_id, 11, 'Aprendo de mis errores.'),
    (@instrumento_id, 12, 'Me imagino usando lo que aprendo en la vida diaria.');

-- Mi día en la escuela (ficticio) · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Mi día en la escuela (ficticio)', 'Cuestionario educativo', 'Pre-Kínder a 2.º básico', 5, 'No … Sí (3 niveles)', 'DISPONIBLE', 'Escucha cada frase con calma y toca la respuesta que más se parezca a ti. Puedes pedir ayuda a la persona que te acompaña.', TRUE, 'Regla simulada: cada opción suma de 1 a 3 puntos y se suman todos los ítems.', NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'No', 1),
    (@instrumento_id, 2, 'Un poco', 2),
    (@instrumento_id, 3, 'Sí', 3);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Me gusta venir a la escuela.'),
    (@instrumento_id, 2, 'Tengo amigos con quienes jugar.'),
    (@instrumento_id, 3, 'Me gusta escuchar cuentos en la sala.'),
    (@instrumento_id, 4, 'Guardo mis cosas cuando termino.'),
    (@instrumento_id, 5, 'Levanto la mano para hablar.'),
    (@instrumento_id, 6, 'Me gusta dibujar y pintar.'),
    (@instrumento_id, 7, 'Me lavo las manos antes de comer.'),
    (@instrumento_id, 8, 'Me gusta cantar y jugar en el recreo.');

-- Organización y manejo del tiempo (ficticio) · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Organización y manejo del tiempo (ficticio)', 'Cuestionario educativo', '7.º a 8.º básico', 8, 'Muy en desacuerdo … Muy de acuerdo (4 niveles)', 'DISPONIBLE', 'Lee cada afirmación y elige qué tan de acuerdo estás. No hay respuestas buenas ni malas.', TRUE, 'Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.', NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'Muy en desacuerdo', 1),
    (@instrumento_id, 2, 'En desacuerdo', 2),
    (@instrumento_id, 3, 'De acuerdo', 3),
    (@instrumento_id, 4, 'Muy de acuerdo', 4);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Planifico mi semana de estudio.'),
    (@instrumento_id, 2, 'Uso una agenda o un calendario.'),
    (@instrumento_id, 3, 'Termino primero lo más importante.'),
    (@instrumento_id, 4, 'Calculo cuánto tiempo necesito para una tarea.'),
    (@instrumento_id, 5, 'Evito dejar mis tareas para el último minuto.'),
    (@instrumento_id, 6, 'Me preparo con anticipación para las evaluaciones.'),
    (@instrumento_id, 7, 'Reviso cada día lo que me falta por hacer.'),
    (@instrumento_id, 8, 'Reservo tiempo para descansar.'),
    (@instrumento_id, 9, 'Ajusto mi plan cuando algo cambia.'),
    (@instrumento_id, 10, 'Cumplo los plazos que me propongo.');

-- Escala simulada C · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Escala simulada C', 'Escala psicométrica (simulada)', '4.º a 8.º básico', 6, 'Nunca … Siempre (4 niveles)', 'DISPONIBLE', 'Marca qué tan seguido te pasa cada frase. Esta escala es inventada para probar la app.', TRUE, 'Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.', NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'Nunca', 1),
    (@instrumento_id, 2, 'A veces', 2),
    (@instrumento_id, 3, 'Casi siempre', 3),
    (@instrumento_id, 4, 'Siempre', 4);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Me gusta resolver desafíos.'),
    (@instrumento_id, 2, 'Disfruto aprender cosas nuevas.'),
    (@instrumento_id, 3, 'Me adapto bien a los cambios de rutina.'),
    (@instrumento_id, 4, 'Me siento tranquilo cuando tengo una evaluación.'),
    (@instrumento_id, 5, 'Comparto mis ideas en grupo.'),
    (@instrumento_id, 6, 'Me siento cómodo al hablar frente al curso.'),
    (@instrumento_id, 7, 'Termino mis actividades a tiempo.'),
    (@instrumento_id, 8, 'Confío en lo que puedo lograr.');

-- Hábitos de lectura y escritura (ficticio) · DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Hábitos de lectura y escritura (ficticio)', 'Cuestionario educativo', '4.º a 6.º básico', 7, 'Nunca … Siempre (sin puntaje)', 'DISPONIBLE', 'Elige con qué frecuencia haces cada actividad. Este cuestionario solo registra tus respuestas y no entrega puntaje.', FALSE, NULL, NULL, NOW(), NOW());
SET @instrumento_id = LAST_INSERT_ID();

INSERT INTO opcion_instrumento (instrumento_id, orden, texto, puntos) VALUES
    (@instrumento_id, 1, 'Nunca', 0),
    (@instrumento_id, 2, 'A veces', 0),
    (@instrumento_id, 3, 'Casi siempre', 0),
    (@instrumento_id, 4, 'Siempre', 0);

INSERT INTO pregunta (instrumento_id, orden, texto) VALUES
    (@instrumento_id, 1, 'Leo un libro por gusto.'),
    (@instrumento_id, 2, 'Escribo en un cuaderno o diario personal.'),
    (@instrumento_id, 3, 'Visito la biblioteca de la escuela.'),
    (@instrumento_id, 4, 'Comento con otros lo que leo.'),
    (@instrumento_id, 5, 'Reviso mi ortografía cuando escribo.'),
    (@instrumento_id, 6, 'Escribo cuentos o historias propias.'),
    (@instrumento_id, 7, 'Leo en voz alta en casa.'),
    (@instrumento_id, 8, 'Busco el significado de las palabras que no conozco.');

-- Prueba estandarizada Y · PENDIENTE_AUTORIZACION
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Prueba estandarizada Y', 'Prueba psicométrica (estructura simulada)', 'Referencial', 20, 'Sin contenido protegido', 'PENDIENTE_AUTORIZACION', 'Estructura simulada. Requiere autorización institucional y licencia para usarse.', FALSE, NULL, NULL, NOW(), NOW());

-- Escala simulada D · NO_DISPONIBLE
INSERT INTO instrumento
    (nombre, tipo, nivel_edad, minutos, escala_texto, estado, instrucciones,
     permite_puntaje, regla_descripcion, creado_por, creado_en, actualizado_en)
VALUES
    ('Escala simulada D', 'Escala psicométrica (simulada)', 'Referencial', 10, 'No disponible', 'NO_DISPONIBLE', 'Instrumento no disponible por el momento.', FALSE, NULL, NULL, NOW(), NOW());
