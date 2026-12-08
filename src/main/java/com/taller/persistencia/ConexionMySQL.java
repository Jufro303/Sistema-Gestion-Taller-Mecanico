package com.taller.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Conexión JDBC a MySQL. Si tu MySQL tiene clave, escríbela en CLAVE. */
public class ConexionMySQL {
    private static final String URL =
            "jdbc:mysql://localhost:3306/taller_mecanico_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
