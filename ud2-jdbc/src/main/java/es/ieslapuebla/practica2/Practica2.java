package es.ieslapuebla.practica2;

import es.ieslapuebla.utilidades.ConexionBD;
import es.ieslapuebla.utilidades.ES;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.sql.*;

public class Practica2 {
    static void main(String[] args) {
        int opcion;
        do {
            opcion = ES.leeEntero(cadenaMenu(), 0, 6);
            switch (opcion) {
                case 1 -> mostrarNumeroMisiones();
                case 2 -> mostrarPorcentajeExito();
                case 3 -> mostrarEstadisticasNave();
                case 4 -> mostrarInfoMisiones();
                case 5 -> registrarPilotaje();
                case 6 -> cambiarNumeroMotores();
                case 0 -> System.out.println("Saliendo...");
            }
        } while (opcion != 0);

    }

    public static void mostrarNumeroMisiones() {
        int idPersonaje = ES.leeEntero("Introduce el ID del personaje: ");

        String sql = "{ ? = CALL fn_num_misiones(?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, idPersonaje);
            cs.execute();

            int numMisiones = cs.getInt(1);
            System.out.println("El piloto con ID " + idPersonaje + " tiene un total de " + numMisiones + " misiones.");
        } catch (SQLException e) {
            System.out.println("Se ha producido un error: " + e.getMessage());
        }
    }

    public static void mostrarPorcentajeExito() {
        int idPersonaje = ES.leeEntero("Introduce el ID del personaje: ");

        String call = "{ ? = CALL fn_porcentaje_exito(?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(call)){
            cs.registerOutParameter(1, Types.DECIMAL);
            cs.setInt(2, idPersonaje);
            cs.execute();

            BigDecimal porcentajeExito = cs.getBigDecimal(1);
            System.out.println("El piloto con ID " + idPersonaje + " tiene un " + porcentajeExito + "% de éxito en misiones.");
        } catch (SQLException e) {
            System.out.println("Se ha producido un error: " + e.getMessage());
        }
    }

    public static void mostrarEstadisticasNave() {
        int idNave = ES.leeEntero("Introduce el ID de la nave: ");

        String sql = "{ CALL sp_estadisticas_nave(?, ?, ?, ?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            // 1) Parámetro IN
            cs.setInt(1, idNave);
            // 2) Parámetros OUT: se registran ANTES de ejecutar
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.registerOutParameter(4, Types.INTEGER);
            // 3) Ejecutar
            cs.execute();
            // 4) Leer los parámetros OUT
            int total_pilotajes = cs.getInt(2);
            int naves_abatidas = cs.getInt(3);
            int total_misiones = cs.getInt(4);
            System.out.println("La nave con ID " + idNave + " ha sido pilotada " + total_pilotajes + " veces.");
            System.out.println("Ha abatido " + naves_abatidas + " naves.");
            System.out.println("Y ha participado en " + total_misiones + " misiones.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void mostrarInfoMisiones() {

    }

    public static void registrarPilotaje() {

    }

    public static void cambiarNumeroMotores() {

    }

    static String cadenaMenu() {
        return """
                -----------OPCIONES----------- 
                    1. Mostrar número misiones.
                    2. Mostrar el porcentaje de éxito.
                    3. Mostrar estadísticas nave.
                    4. Información de misiones.
                    5. Registrar pilotaje.
                    6. Actualizar número de motores.
                    0. Salir
                Elige una opción: 
                """;
    }
}
