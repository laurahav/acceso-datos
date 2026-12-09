USE naves;

DROP TRIGGER IF EXISTS bi_pilota_validar;
DELIMITER $$
CREATE TRIGGER bi_pilota_validar
BEFORE INSERT ON pilota
FOR EACH ROW
BEGIN
 IF NEW.naves_abatidas < 0 THEN
 SIGNAL SQLSTATE '45000'
 SET MESSAGE_TEXT = 'Las naves abatidas no pueden ser negativas';
 END IF;
 IF NEW.fecha > NOW() THEN
 SIGNAL SQLSTATE '45000'
 SET MESSAGE_TEXT = 'La fecha del pilotaje no puede ser futura';
 END IF;
END$$
DELIMITER ;


DROP TRIGGER IF EXISTS bi_personaje_normalizar;
DELIMITER $$
CREATE TRIGGER bi_personaje_normalizar
BEFORE INSERT ON personaje
FOR EACH ROW
BEGIN
    SET NEW.nombre = TRIM(NEW.nombre);
    IF NEW.tipo IS NULL OR TRIM(NEW.tipo) = '' THEN
        SET NEW.tipo = 'Otro';
    END IF;
END$$
DELIMITER ;

DROP TABLE IF EXISTS nave_log;
CREATE TABLE nave_log (
 id_log INT AUTO_INCREMENT PRIMARY KEY,
 id_nave INT NOT NULL,
 motores_antes INT NOT NULL,
 motores_despues INT NOT NULL,
 usuario VARCHAR(100) NOT NULL,
 fecha DATETIME NOT NULL
);

DROP TRIGGER IF EXISTS au_nave_auditar;
DELIMITER $$
CREATE TRIGGER au_nave_auditar
AFTER UPDATE ON nave
FOR EACH ROW
BEGIN
 IF NEW.motores <> OLD.motores THEN
 INSERT INTO nave_log (id_nave, motores_antes, motores_despues,
 usuario, fecha)
 VALUES (OLD.id_nave, OLD.motores, NEW.motores, USER(), NOW());
 END IF;
END$$
DELIMITER ;
