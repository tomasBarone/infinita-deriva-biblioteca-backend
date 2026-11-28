SET @dbname = DATABASE();

-- 1. Agregar columna usuario_id si no existe
SET @col_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @dbname
      AND TABLE_NAME = 'orden'
      AND COLUMN_NAME = 'usuario_id'
);

SET @sql_col = IF(
    @col_exists = 0,
    'ALTER TABLE orden ADD COLUMN usuario_id BIGINT NULL',
    'SELECT 1'
);

PREPARE stmt_col FROM @sql_col;
EXECUTE stmt_col;
DEALLOCATE PREPARE stmt_col;

-- 2. Agregar foreign key FK_orden_usuario si no existe
SET @fk_exists = (
    SELECT COUNT(*)
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = @dbname
      AND TABLE_NAME = 'orden'
      AND CONSTRAINT_NAME = 'FK_orden_usuario'
      AND CONSTRAINT_TYPE = 'FOREIGN KEY'
);

SET @sql_fk = IF(
    @fk_exists = 0,
    'ALTER TABLE orden ADD CONSTRAINT FK_orden_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)',
    'SELECT 1'
);

PREPARE stmt_fk FROM @sql_fk;
EXECUTE stmt_fk;
DEALLOCATE PREPARE stmt_fk;