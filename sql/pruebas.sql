USE naves;
CALL sp_saludar('Laura');


-- Variables de usuario (@nombre). No se declaran, no tienen tipo fijo y valen NULL hasta que le asigne un valor.
-- SET @var = 5;
-- Duran mientras dura la conexión y cada conexión tiene la suya.
-- Las usamos en WKB para recoger los parámetros OUT e INOUT


CALL sp_doblar(22, @res);
SELECT @res;

SET @a = 10;
CALL sp_incrementar(@a);
SELECT @a;

CALL sp_resumen_abatidos(2, @t, @msg);
SELECT @t, @msg; -- 13, 'Piloto experto' (Luke Skywalker)


CALL sp_naves_de_personaje(1);



