package cl.duoc.fitzroya.mividacomounarbol.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // Dirección de la base de datos "fitzroya" en MySQL de XAMPP (servidor local, puerto 3306)
    private static final String URL = "jdbc:mysql://localhost:3306/fitzroya";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    // Constructor privado: nadie necesita crear objetos de esta clase, solo usar sus métodos
    private ConexionBD() {
    }

    // Abre y entrega una conexión nueva a la base de datos
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Cierra la conexión si está abierta
    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}