package cl.audionorte.database;

import cl.audionorte.dao.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** ÚNICA clase con parámetros de conexión a MySQL. */
public final class ConexionMySQL {

    private static final String URL = "jdbc:mysql://localhost:3306/audionorte_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "audionorte";
    private static final String CLAVE = "audionorte";

    private ConexionMySQL() {
    }

    /** Abre y retorna una conexión JDBC activa hacia audionorte_db. */
    public static Connection abrir() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos AudioNorte.", e);
        }
    }

    /** Cierra de forma segura una conexión abierta. */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                throw new PersistenciaException("No fue posible cerrar la conexión con MySQL.", e);
            }
        }
    }
}