USE naves;
-- IN
DROP PROCEDURE IF EXISTS sp_saludar;

DELIMITER $$
CREATE PROCEDURE sp_saludar(IN p_nombre VARCHAR(30))
BEGIN
    SELECT CONCAT('Hola, ', p_nombre, '!') AS saludo;
END$$

DELIMITER ;

-- OUT
DROP PROCEDURE IF EXISTS sp_doblar;

DELIMITER $$
CREATE PROCEDURE sp_doblar(IN p_numero INT, OUT p_resultado INT)
BEGIN
    SET p_resultado = p_numero * 2;
END$$
DELIMITER ;

-- INOUT
DROP PROCEDURE IF EXISTS sp_incrementar;

DELIMITER $$
CREATE PROCEDURE sp_incrementar(INOUT p_x INT)
BEGIN
    SET p_x = p_x + 1;
END$$
DELIMITER ;

-- EJEMPLO COMPLETO
DROP PROCEDURE IF EXISTS sp_resumen_abatidos;

DELIMITER $$
CREATE PROCEDURE sp_resumen_abatidos(
    IN p_id_personaje INT,
    OUT p_total INT,
    OUT p_mensaje VARCHAR(50)
)
BEGIN
    SELECT COALESCE(SUM(naves_abatidas), 0)
    INTO p_total
    FROM pilota
    WHERE id_personaje = p_id_personaje;

    IF p_total > 10 THEN
        SET p_mensaje = 'Piloto experto';
    ELSE
        SET p_mensaje = 'Piloto novato';
    END IF;
END$$

DELIMITER ;

-- Devuelve filas
DROP PROCEDURE IF EXISTS sp_naves_de_personaje;

DELIMITER $$
CREATE PROCEDURE sp_naves_de_personaje(IN p_id_personaje INT)
BEGIN
    SELECT n.descripcion, p.fecha, p.naves_abatidas
    FROM pilota p
    JOIN nave n ON n.id_nave = p.id_nave
    WHERE p.id_personaje = p_id_personaje
    ORDER BY p.fecha;
END$$

DELIMITER ;


-- SIGNAL
DROP PROCEDURE IF EXISTS sp_insertar_mision;
DELIMITER $$
CREATE PROCEDURE sp_insertar_mision(
    IN p_id_personaje INT,
    IN p_id_nave INT,
    IN p_fecha_inicio DATETIME,
    IN p_fecha_fin DATETIME,
    IN p_objetivo VARCHAR(100),
    IN p_exito BOOLEAN,
    OUT p_id_mision INT
)
BEGIN
    IF p_fecha_fin IS NOT NULL AND p_fecha_fin < p_fecha_inicio THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'La fecha de fin no puede ser anterior a la de inicio';
    END IF;
    INSERT INTO mision (id_personaje, id_nave, fecha_inicio, fecha_fin, objetivo, exito)
    VALUES (p_id_personaje, p_id_nave, p_fecha_inicio, p_fecha_fin, p_objetivo, p_exito);
    SET p_id_mision = LAST_INSERT_ID(); -- ID autoincremental generado
END$$

DELIMITER ;