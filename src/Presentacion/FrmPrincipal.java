package Presentacion;
 
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
 
public class FrmPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;
 
	private CardLayout cl_jpcontenedor = new CardLayout();
	private JPanel jpcontenedor = new JPanel(cl_jpcontenedor); // aquí se apilan todos los paneles
 
	public FrmPrincipal() {
		//CONFIGURACION DE LA VENTANA
		setTitle("Gestión de Inventario - Supermercado");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //Cerrar al presionar X
		setSize(900, 560); //Define tamaño de pantalla
		setLocationRelativeTo(null); //centra la pantalla
		getContentPane().setLayout(new BorderLayout(0, 0));
 
		//CONFIGURACION DE TITULO
		JPanel jpTitulo = new JPanel();
		jpTitulo.setBackground(SystemColor.inactiveCaption);
		getContentPane().add(jpTitulo, BorderLayout.NORTH);
		jpTitulo.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
 
		JLabel lblTitulo = new JLabel("Programa de Gestion de Inventario en Supermercado");
		lblTitulo.setForeground(Color.BLACK);
		lblTitulo.setFont(new Font("Tahoma", Font.PLAIN, 12));
		jpTitulo.add(lblTitulo);
 
		//CONFIGURACION DE MENU
		JPanel jpMenu = new JPanel();
		jpMenu.setPreferredSize(new Dimension(150, 0));
		jpMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); //Bordes
		jpMenu.setLayout(new GridLayout(0, 1, 0, 10)); // 1 columna, 10px de espacio entre botones
		getContentPane().add(jpMenu, BorderLayout.WEST);
 
		//PANELES
		getContentPane().add(jpcontenedor, BorderLayout.CENTER);
 
		//Se registra cada panel con un nombre
		jpcontenedor.add(new PnlCategoria(), "categoria");
		jpcontenedor.add(new PnlProveedor(), "proveedor");
		jpcontenedor.add(new PnlProducto(), "producto");
		jpcontenedor.add(new PnlMovimiento(), "movimiento");
		jpcontenedor.add(new PnlReportes(), "reportes");

<<<< presentacion2
		
		//BOTONES
		JButton btnCategoria = new JButton("CATEGORIA");
		btnCategoria.setFont(new Font("Tahoma", Font.BOLD, 10));
		btnCategoria.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl_jpcontenedor.show(jpcontenedor, "categoria");
			}
		});
		jpMenu.add(btnCategoria);
 
		
		JButton btnProveedor = new JButton("PROVEEDOR");
		btnProveedor.setFont(new Font("Tahoma", Font.BOLD, 10));
		btnProveedor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl_jpcontenedor.show(jpcontenedor, "proveedor");
			}
		});
		jpMenu.add(btnProveedor);
 
		
		JButton btnProducto = new JButton("PRODUCTO");
		btnProducto.setFont(new Font("Tahoma", Font.BOLD, 10));
		btnProducto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl_jpcontenedor.show(jpcontenedor, "producto");
			}
		});
		jpMenu.add(btnProducto);
 
		
		JButton btnMovimiento = new JButton("MOVIMIENTO");
		btnMovimiento.setFont(new Font("Tahoma", Font.BOLD, 10));
		btnMovimiento.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl_jpcontenedor.show(jpcontenedor, "movimiento");
			}
		});
		jpMenu.add(btnMovimiento);
 
		JButton btnReporte = new JButton("REPORTE");
		btnReporte.setFont(new Font("Tahoma", Font.BOLD, 10));
		btnReporte.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl_jpcontenedor.show(jpcontenedor, "reportes");
			}
		});
		jpMenu.add(btnReporte);
 
		//SALIR
		JPanel jpSalida = new JPanel();
		jpSalida.setBackground(SystemColor.activeCaption);
		getContentPane().add(jpSalida, BorderLayout.SOUTH);
 
		JButton btnCerrar = new JButton("Cerrar Programa");
		btnCerrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose(); // cierra la ventana
			}
		});
		jpSalida.add(btnCerrar);
	}
}
====

>>>> main
