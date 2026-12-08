package com.taller;

import com.taller.persistencia.ClienteDAO;
import com.taller.persistencia.ConexionMySQL;
import com.taller.persistencia.OrdenDAO;
import com.taller.persistencia.VehiculoDAO;
import com.taller.servicio.TallerService;
import com.taller.vista.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ConexionMySQL.obtener().close(); // prueba rápida: ¿responde MySQL?
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "No se pudo conectar a MySQL:\n" + e.getMessage()
                        + "\n\nRevisa que MySQL esté encendido, que ejecutaste schema.sql\ny la clave en ConexionMySQL.java.",
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
                return;
            }
            TallerService servicio = new TallerService(new ClienteDAO(), new VehiculoDAO(), new OrdenDAO());
            new VentanaPrincipal(servicio).setVisible(true);
        });
    }
}
