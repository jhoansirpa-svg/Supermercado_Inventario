package Presentacion;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JButton;
import java.awt.Font;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class FrmPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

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
					FrmPrincipal frame = new FrmPrincipal();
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
	public FrmPrincipal() 
	{
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 530, 400);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel JpCabecera = new JPanel();
		JpCabecera.setBounds(10, 11, 493, 23);
		contentPane.add(JpCabecera);
		
		JLabel lblSupermercado = new JLabel("Supermercado");
		lblSupermercado.setFont(new Font("Tahoma", Font.BOLD, 13));
		JpCabecera.add(lblSupermercado);
		
		JPanel JpBarra_Salida = new JPanel();
		JpBarra_Salida.setBounds(10, 315, 493, 35);
		contentPane.add(JpBarra_Salida);
		
		JButton btnSalida = new JButton("Salida");
		btnSalida.setFont(new Font("Tahoma", Font.PLAIN, 13));
		JpBarra_Salida.add(btnSalida);
		
		JButton btnCategoria = new JButton("Categoria");
		btnCategoria.setBounds(10, 45, 89, 23);
		contentPane.add(btnCategoria);
		
		JButton btnProveedor = new JButton("Proveedor");
		btnProveedor.setBounds(10, 105, 89, 23);
		contentPane.add(btnProveedor);
		
		JButton btnReporte = new JButton("Reporte");
		btnReporte.setBounds(10, 285, 89, 23);
		contentPane.add(btnReporte);
		
		JButton btnMovimiento = new JButton("Movimiento");
		btnMovimiento.setBounds(10, 225, 89, 23);
		contentPane.add(btnMovimiento);
		
		JButton btnProducto = new JButton("Producto");
		btnProducto.setBounds(10, 165, 89, 23);
		contentPane.add(btnProducto);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(109, 45, 395, 264);
		contentPane.add(scrollPane);
		
		JTextArea textArea = new JTextArea();
		scrollPane.setViewportView(textArea);

	}
}
