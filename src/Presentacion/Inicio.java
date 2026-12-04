package Presentacion;

import java.awt.EventQueue; //Abre la ventana de forma segura en Swing
import java.sql.Connection; //Determina el tipo de conexion: Abierta
import java.sql.SQLException; //Captura los errores 
import javax.swing.JOptionPane; // Muestra el cuadro de error
import Datos.ConexionBD; //Conecta con datos

<<<< presentacion2
public class Inicio {
	public static void main(String[] args) {
		
		//PRUEBA DE CONEXION A BASE DE DATOS Y MENSAJE DE ERROR
		try(Connection con= ConexionBD.conectar()){
			System.out.println("Conexion correcta a la base de datos bd_supermercado");
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			return;
		}
		
		//Crea y hace visible un Panel FrmPrincipal
		EventQueue.invokeLater(() -> new FrmPrincipal().setVisible(true));
	}
}
====

>>>> main
