-- =============================================================
-- MIGRACIÓN V4 -> V5: ACCESO CON USUARIO Y CONTRASEÑA
-- Ejecutar solo si ya existe una base creada con la versión V4.
-- Todos los usuarios existentes reciben temporalmente: Icpna2026*
-- =============================================================

USE icpna_reservas;

SET @columna_existe = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'contrasena'
);

SET @agregar_columna = IF(
    @columna_existe = 0,
    'ALTER TABLE usuario ADD COLUMN contrasena VARCHAR(255) NULL AFTER username',
    'SELECT 1'
);

PREPARE sentencia FROM @agregar_columna;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

UPDATE usuario
SET contrasena = '$2b$10$if/xTFkhxpZs6jTRdIza.OyqZVwX4WePmEfue7zSNzVg/FV1H//ie'
WHERE contrasena IS NULL OR contrasena = '';

ALTER TABLE usuario MODIFY COLUMN contrasena VARCHAR(255) NOT NULL;
