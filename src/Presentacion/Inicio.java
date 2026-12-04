package Presentacion;

import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import Datos.ConexionBD;

public class Inicio {
    public static void main(String[] args) {
        // Prueba de conexión a la base de datos
        try (Connection con = ConexionBD.conectar()) {
            System.out.println("Conexión correcta a la base de datos bd_supermercado");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error de conexión: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Abre la ventana principal
        EventQueue.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}