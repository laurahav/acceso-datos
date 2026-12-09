package es.ieslapuebla.practica1;

import es.ieslapuebla.utilidades.ConexionBD;
import es.ieslapuebla.utilidades.ES;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Practica1 {
    static void main(String[] args) {
        int opcion;
        do {
            opcion = ES.leeEntero(cadenaMenu(), 0, 5);
            switch (opcion) {
                case 1 -> mostrarPersonajes();
                case 2 -> mostrarNaves();
                case 3 -> insertarNave();
                case 4 -> editarNave();
                case 5 -> consultarPilotosEnUnAnio();
                case 0 -> System.out.println("Saliendo...");
            }
        } while (opcion != 0);

    }

    public static void insertarMision(int idPersonaje, int idNave, LocalDate fechaInicio, LocalDate fechaFin, String objetivo, boolean exito) {
        String sql = "{ CALL sp_insertar_mision(?, ?, ?, ?, ?, ?, ?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)){
            cs.setInt(1, idPersonaje);
            cs.setInt(2, idNave);
            cs.setObject(3, fechaInicio);
            cs.setObject(4, fechaFin);
            cs.setString(5, objetivo);
            cs.setBoolean(6, exito);
            cs.registerOutParameter(7, Types.INTEGER);
            cs.execute();
            int idMision = cs.getInt(7);
            System.out.println("La id es " + idMision);
        } catch (SQLException e) {
            System.out.println("No se pudo insertar la misión: " + e.getMessage());
        }
    }

    public static void mostrarNavesDePersonaje(int idPersonaje) {
        String sql = "{ CALL sp_naves_de_personaje(?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, 1);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getString("descripcion") + " | " + rs.getObject("fecha", LocalDateTime.class) + " | " + rs.getInt("naves_abatidas"));
                }
            }
        } catch (SQLException e) {

        }
    }

    public static void mostrarResumenAbatidos(int idPersonaje) {
        String sql = "{ CALL sp_resumen_abatidos(?, ?, ?) }";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            // 1) Parámetro IN
            cs.setInt(1, idPersonaje);
            // 2) Parámetros OUT: se registran ANTES de ejecutar
            cs.registerOutParameter(2, Types.INTEGER); // p_total
            cs.registerOutParameter(3, Types.VARCHAR); // p_mensaje
            // 3) Ejecutar
            cs.execute();
            // 4) Leer los parámetros OUT
            int total = cs.getInt(2);
            String mensaje = cs.getString(3);
            System.out.println("El personaje " + idPersonaje + " ha abatido "
                    + total + " naves.");
            System.out.println("Comentario: " + mensaje);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    static void mostrarPersonajes() {
        try(Connection con = ConexionBD.getConnection()) {
            String sql = "SELECT * FROM personaje ORDER BY id_personaje";
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                try(ResultSet rs = ps.executeQuery()) {
                    System.out.println("-------RESULTADO-------");
                    while(rs.next()) {
                        long id = rs.getLong("id_personaje");
                        String nombre = rs.getString("nombre");
                        String descripcion = rs.getString("descripcion");
                        String tipo = rs.getString("tipo");

                        System.out.printf("Personaje %d: %s - %s - %s%n", id, nombre, descripcion, tipo);
                    }
                    System.out.println();
                }
            }
        } catch (SQLException e) {
            System.out.println("Ha ocurrido un error de conexión: " + e.getMessage());
        }
    }

    static void mostrarNaves() {
        try(Connection con = ConexionBD.getConnection()) {
            String sql = "SELECT * FROM nave ORDER BY id_nave";
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                try(ResultSet rs = ps.executeQuery()) {
                    System.out.println("-------RESULTADO-------");
                    while(rs.next()) {
                        long id = rs.getLong("id_nave");
                        String descripcion = rs.getString("descripcion");
                        long motores = rs.getLong("motores");

                        System.out.printf("Nave %d: %s - %d motores%n", id, descripcion, motores);
                    }
                    System.out.println();
                }
            }
        } catch (SQLException e) {
            System.out.println("Ha ocurrido un error de conexión: " + e.getMessage());
        }
    }

    static void insertarNave() {
        long id = ES.leeEntero("Introduce el ID de la nave que quieres insertar: ");
        String descripcion = ES.leeCadena("Introduce la descripción de la nave: ");
        long motores = ES.leeEntero("Introduce la cantidad de motores que tiene la nave: ");

        try(Connection con = ConexionBD.getConnection()) {
            String sql = "INSERT INTO nave (id_nave, descripcion, motores) VALUES (?,?,?)";
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.setString(2, descripcion);
                ps.setLong(3, motores);

                int registrosAfectados = ps.executeUpdate();
                System.out.printf("Se ha(n) añadido %d naves a la base de datos.%n", registrosAfectados);
            } catch (SQLException e) {
                System.out.println("Ya exsite una nave con el ID " + id + ".");
            }
        } catch (SQLException e) {
            System.out.println("Ha ocurrido un error de conexión: " + e.getMessage());
        }

    }

    static void editarNave() {
        long id = ES.leeEntero("Introduce el ID de la nave que quieres editar: ");
        long motores = ES.leeEntero("Introduce el nuevo número de motores de la nave: ");
        try (Connection con = ConexionBD.getConnection()){
            String sql = "UPDATE nave SET motores = ? WHERE id_nave = ?";
            try (PreparedStatement ps  = con.prepareStatement(sql)){
                ps.setLong(1, motores);
                ps.setLong(2, id);

                int registrosAfectados = ps.executeUpdate();
                if (registrosAfectados > 0) {
                    System.out.printf("La nave con el ID %d ha actualizado su número de motores a %d.", id, motores);
                } else {
                    System.out.println("No existe ninguna nave con el ID " + id + ", por tanto, no se ha actualizado el número de motores.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Ha ocurrido un error de conexión: " +  e.getMessage());
        }
    }

    static void consultarPilotosEnUnAnio() {
        int anio = ES.leeEntero("Introduzca el año que quieras consultar: ");
        LocalDate fecha = LocalDate.of(anio,1,1);
        try(Connection con = ConexionBD.getConnection()) {
            String sql = "SELECT DISTINCT nombre FROM personaje a JOIN pilota b ON a.id_personaje = b.id_personaje WHERE fecha < ? ORDER BY a.nombre";
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setObject(1, fecha);
                try(ResultSet rs = ps.executeQuery()) {
                    System.out.println("-------RESULTADO-------");
                    while(rs.next()) {
                        String nombre = rs.getString("nombre");
                        System.out.println(nombre);
                    }
                    System.out.println();
                }
            }
        } catch (SQLException e) {
            System.out.println("Ha ocurrido un error de conexión: " + e.getMessage());
        }
    }

    public static void registrarPilotaje(int idPersonaje, int idNave, LocalDate fecha, int navesAbatidas) {
        String sql = "INSERT INTO pilota (id_personaje, id_nave, fecha, naves_abatidas) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPersonaje);
            ps.setInt(2, idNave);
            ps.setObject(3, fecha.atStartOfDay());
            ps.setInt(4, navesAbatidas);
            ps.executeUpdate();
            System.out.println("Pilotaje registrado.");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println(" SQLState: " + e.getSQLState() + " | código: " + e.getErrorCode());
        }

    }

    static String cadenaMenu() {
        return """
                -----------OPCIONES----------- 
                    1. Mostrar todos los personajes.
                    2. Mostrar todas las naves.
                    3. Insertar nave nueva.
                    4. Editar una nave existente.
                    5. Mostrar personajes que han pilotado al menos una nave antes de un año específico.
                    0. Salir
                Elige una opción: 
                """;
    }
}
