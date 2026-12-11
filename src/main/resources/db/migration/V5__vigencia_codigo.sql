-- -----------------------------------------------------
-- MPAZ PsicoEvalúa · Vigencia del código de acceso
-- El psicólogo elige cuántos minutos tiene el estudiante para ingresar por primera vez.
-- Las aplicaciones existentes quedan con el valor por defecto de 30 minutos.
-- -----------------------------------------------------

ALTER TABLE aplicacion
    ADD COLUMN vigencia_minutos INT NOT NULL DEFAULT 30 AFTER vence_en,
    ADD CONSTRAINT aplicacion_vigencia_minutos_CHK CHECK (vigencia_minutos BETWEEN 1 AND 43200);
