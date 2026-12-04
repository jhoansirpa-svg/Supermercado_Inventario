package Presentacion;

<<<< presentacion2
import javax.swing.JPanel;

public class PnlMovimiento extends JPanel {
====

>>>> main

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class PnlMovimiento extends JFrame 
{

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtboxCategoria;
	private JTextField txtboxProveedor;
	private JTextField txtboxCantidad;
	private JTextField txtboxRegistro;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) 
	{
		EventQueue.invokeLater(new Runnable() 
		{
			public void run() 
			{
				try 
				{
					PnlMovimiento frame = new PnlMovimiento();
					frame.setVisible(true);
				} 
				catch (Exception e) 
				{
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public PnlMovimiento() 
	{
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 280, 280);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel JpCabecera = new JPanel();
		JpCabecera.setBounds(10, 11, 244, 26);
		contentPane.add(JpCabecera);
		
		JLabel lblTitulo = new JLabel("Movimiento");
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 15));
		JpCabecera.add(lblTitulo);
		
		JLabel lblCategoria = new JLabel("Producto");
		lblCategoria.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblCategoria.setBounds(10, 50, 58, 14);
		contentPane.add(lblCategoria);
		
		JLabel lblFecha = new JLabel("Fecha");
		lblFecha.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblFecha.setBounds(10, 91, 58, 14);
		contentPane.add(lblFecha);
		
		txtboxCategoria = new JTextField();
		txtboxCategoria.setBounds(78, 48, 176, 20);
		contentPane.add(txtboxCategoria);
		txtboxCategoria.setColumns(10);
		
		txtboxProveedor = new JTextField();
		txtboxProveedor.setBounds(78, 89, 176, 20);
		contentPane.add(txtboxProveedor);
		txtboxProveedor.setColumns(10);
		
		JLabel lblCantidad = new JLabel("Cantidad");
		lblCantidad.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblCantidad.setBounds(10, 132, 58, 14);
		contentPane.add(lblCantidad);
		
		txtboxCantidad = new JTextField();
		txtboxCantidad.setColumns(10);
		txtboxCantidad.setBounds(78, 130, 176, 20);
		contentPane.add(txtboxCantidad);
		
		txtboxRegistro = new JTextField();
		txtboxRegistro.setColumns(10);
		txtboxRegistro.setBounds(78, 171, 176, 20);
		contentPane.add(txtboxRegistro);
		
		JLabel lblRegistro = new JLabel("Tipo");
		lblRegistro.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblRegistro.setBounds(10, 173, 58, 14);
		contentPane.add(lblRegistro);
		
		JPanel panel = new JPanel();
		panel.setBounds(10, 202, 244, 35);
		contentPane.add(panel);
		
		JButton btnRegistrar = new JButton("Registrar");
		panel.add(btnRegistrar);
		btnRegistrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		btnRegistrar.setFont(new Font("Tahoma", Font.PLAIN, 12));

	}
}
