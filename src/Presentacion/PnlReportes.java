package Presentacion;

<<<< presentacion2
import javax.swing.JPanel;

public class PnlReportes extends JPanel{
====

>>>> main

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JMenu;

public class PnlReportes extends JFrame {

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
					PnlReportes frame = new PnlReportes();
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
	public PnlReportes() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 350, 351);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel JpCabecera = new JPanel();
		JpCabecera.setBounds(10, 11, 314, 24);
		contentPane.add(JpCabecera);
		
		JLabel lblReportes = new JLabel("Reportes");
		lblReportes.setFont(new Font("Tahoma", Font.BOLD, 13));
		JpCabecera.add(lblReportes);
		
		JButton btnExportar = new JButton("Exportar");
		btnExportar.setBounds(117, 278, 89, 23);
		contentPane.add(btnExportar);
		
		JLabel lblFechas = new JLabel("Fechas Inicio");
		lblFechas.setBounds(20, 46, 70, 14);
		contentPane.add(lblFechas);

	}
}
