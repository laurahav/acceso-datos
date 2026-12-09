-- =============================================================
--  Práctica 2 · Procedimientos y funciones almacenados (BD naves)
--  PLANTILLA: renombrad este fichero a rutinas.sql y completadlo.
--  Ejecutadlo conectados como root, después de creaBD.sql y cargaBD.sql.
--  Normas: prefijos fn_/sp_/p_/v_; ningún parámetro ni variable
--  puede llamarse igual que una columna.
-- =============================================================
-- Aconsejable: los mensajes de SIGNAL llevan tildes (ver creaBD.sql)
SET NAMES utf8mb4;
USE naves;

-- -------------------------------------------------------------
-- 1. fn_num_misiones(p_id_personaje INT) RETURNS INT
--    Número de misiones del personaje (0 si no tiene).
-- -------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_num_misiones;
DELIMITER $$
CREATE FUNCTION fn_num_misiones(p_id_personaje INT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE v_total INT;
    SELECT COUNT(*) INTO v_total
    FROM mision
    WHERE id_personaje = p_id_personaje;
    RETURN v_total;
END $$
DELIMITER ;

-- -------------------------------------------------------------
-- 2. fn_porcentaje_exito(p_id_personaje INT) RETURNS DECIMAL(5,2)
--    % de misiones con éxito. NULL si no tiene misiones.
-- -------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_porcentaje_exito;
DELIMITER $$
CREATE FUNCTION fn_porcentaje_exito(p_id_personaje INT)
RETURNS DECIMAL(5, 2)
READS SQL DATA
BEGIN
    DECLARE v_num_exitos, v_total_misiones INT;
    SELECT COUNT(*), COALESCE(SUM(exito), 0) INTO v_total_misiones, v_num_exitos
    FROM mision
    WHERE id_personaje = p_id_personaje;

    IF v_total_misiones = 0 THEN
        RETURN NULL;
    END IF;

    RETURN (v_num_exitos * 100) / v_total_misiones;
END $$
DELIMITER ;


-- -------------------------------------------------------------
-- 3. sp_estadisticas_nave(IN p_id_nave INT, OUT p_pilotajes INT,
--                         OUT p_abatidas INT, OUT p_misiones INT)
--    SIGNAL si la nave no existe:
--      'No existe ninguna nave con ese código'
-- -------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_estadisticas_nave;
DELIMITER $$
CREATE PROCEDURE sp_estadisticas_nave(
    IN p_id_nave INT, 
    OUT p_pilotajes INT, 
    OUT p_abatidas INT, 
    OUT p_misiones INT)
BEGIN 
    IF NOT EXISTS (SELECT 1 FROM nave WHERE id_nave = p_id_nave) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No existe ninguna nave con ese ID.';
    END IF;

    SELECT COUNT(*), COALESCE(SUM(naves_abatidas), 0) INTO p_pilotajes, p_abatidas
    FROM pilota
    WHERE id_nave = p_id_nave;

    SELECT COUNT(*) INTO p_misiones
    FROM mision
    WHERE id_nave = p_id_nave;
END
DELIMITER ;

-- -------------------------------------------------------------
-- 4. sp_misiones_de_personaje(IN p_id_personaje INT)
--    Devuelve filas: id_mision, nave (descripción), fecha_inicio,
--    fecha_fin, objetivo, exito; ordenadas por fecha_inicio.
-- -------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_misiones_de_personaje;
DELIMITER $$
CREATE PROCEDURE sp_misiones_de_personaje(IN p_id_personaje INT)
BEGIN
    SELECT m.id_mision, n.descripcion AS nave, m.fecha_inicio, m.fecha_fin, m.objetivo, m.exito
    FROM mision m
    JOIN nave n ON m.id_nave = n.id_nave
    WHERE m.id_personaje = p_id_personaje
    ORDER BY m.fecha_inicio, m.id_mision;
END
DELIMITER ;

-- -------------------------------------------------------------
-- 5. sp_registrar_pilotaje(IN p_id_personaje INT, IN p_id_nave INT,
--                          IN p_fecha DATETIME, IN p_naves_abatidas INT)
--    Inserta en pilota. SIGNAL con estos mensajes:
--      'No existe ningún personaje con ese código'
--      'No existe ninguna nave con ese código'
--      'El número de naves abatidas no puede ser negativo'
--      'La fecha no puede ser posterior a la actual'
-- -------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_registrar_pilotaje;
DELIMITER $$
CREATE PROCEDURE sp_registrar_pilotaje(
    IN p_id_personaje INT, 
    IN p_id_nave INT,
    IN p_fecha DATETIME,
    IN p_naves_abatidas INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM personaje WHERE id_personaje = p_id_personaje) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No existe ningún personaje con ese código.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM nave WHERE id_nave = p_id_nave) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No existe ninguna nave con ese código.';
    END IF;

    IF p_fecha > NOW() THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La fecha no puede ser posterior a la actual.';
    END IF;

    IF p_naves_abatidas < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El número de naves abatidas no puede ser negativo.';
    END IF;

    INSERT INTO pilota(id_personaje, id_nave, fecha, naves_abatidas)
    VALUES (p_id_personaje, p_id_nave, p_fecha, p_naves_abatidas);
END
DELIMITER ;

-- -------------------------------------------------------------
-- 6. sp_ajustar_motores(IN p_id_nave INT, INOUT p_motores INT)
--    p_motores entra con los motores que se añaden (negativo = quitar)
--    y sale con el total resultante. SIGNAL con estos mensajes:
--      'No existe ninguna nave con ese código'
--      'La nave debe tener al menos un motor'
-- -------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_ajustar_motores;
DELIMITER $$
-- CREATE PROCEDURE ...
DELIMITER ;
