package Presentacion;

<<<< presentacion2
import javax.swing.JPanel;

public class PnlProducto extends JPanel {
====
>>>> main

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

public class PnlProducto extends JFrame 
{

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtboxNombre;
	private JTextField txtboxCodigo;
	private JTextField txtboxStock;
	private JTextField textField;
	private JTextField txtboxCategoria;
	private JTextField textField_1;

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
					PnlProducto frame = new PnlProducto();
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
	public PnlProducto() 
	{
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 280, 376);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		txtboxNombre = new JTextField();
		txtboxNombre.setColumns(10);
		txtboxNombre.setBounds(78, 43, 176, 20);
		contentPane.add(txtboxNombre);
		
		JLabel lblNombre = new JLabel("Nombre");
		lblNombre.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblNombre.setBounds(10, 45, 58, 14);
		contentPane.add(lblNombre);
		
		JLabel lblCodigo = new JLabel("Codigo");
		lblCodigo.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblCodigo.setBounds(10, 86, 58, 14);
		contentPane.add(lblCodigo);
		
		txtboxCodigo = new JTextField();
		txtboxCodigo.setColumns(10);
		txtboxCodigo.setBounds(78, 84, 176, 20);
		contentPane.add(txtboxCodigo);
		
		JPanel JpCabecera = new JPanel();
		JpCabecera.setBounds(10, 0, 244, 32);
		contentPane.add(JpCabecera);
		
		JLabel lblTitulo = new JLabel("Producto");
		JpCabecera.add(lblTitulo);
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		txtboxStock = new JTextField();
		txtboxStock.setColumns(10);
		txtboxStock.setBounds(101, 125, 153, 20);
		contentPane.add(txtboxStock);
		
		JLabel lblStockActual = new JLabel("Stock Actual");
		lblStockActual.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblStockActual.setBounds(10, 127, 81, 14);
		contentPane.add(lblStockActual);
		
		textField = new JTextField();
		textField.setColumns(10);
		textField.setBounds(101, 166, 153, 20);
		contentPane.add(textField);
		
		JLabel lblStockMinimo = new JLabel("Stock Minimo");
		lblStockMinimo.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblStockMinimo.setBounds(10, 168, 81, 14);
		contentPane.add(lblStockMinimo);
		
		txtboxCategoria = new JTextField();
		txtboxCategoria.setColumns(10);
		txtboxCategoria.setBounds(78, 207, 176, 20);
		contentPane.add(txtboxCategoria);
		
		JLabel lblCategoria = new JLabel("Categoria");
		lblCategoria.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblCategoria.setBounds(10, 209, 58, 14);
		contentPane.add(lblCategoria);
		
		textField_1 = new JTextField();
		textField_1.setColumns(10);
		textField_1.setBounds(78, 248, 176, 20);
		contentPane.add(textField_1);
		
		JLabel lblProveedor = new JLabel("Proveedor");
		lblProveedor.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblProveedor.setBounds(10, 250, 58, 14);
		contentPane.add(lblProveedor);
		
		JButton btnRegistrar = new JButton("Registrar");
		btnRegistrar.setBounds(78, 303, 89, 23);
		contentPane.add(btnRegistrar);

	}
}
