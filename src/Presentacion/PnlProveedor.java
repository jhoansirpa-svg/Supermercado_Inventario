package Presentacion;

<<<< presentacion2
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
====

>>>> main

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import Logica.Proveedor;

public class PnlProveedor extends JPanel {
	private static final long serialVersionUID = 1L;
	
	//ATRIBUTOS DE CLASE/VARIABLES
	private JTextField txtNit;
	private JTextField txtRazonSocial;
	private JTextField txtTelefono;
	private JTextField txtRubro;
	private int idSeleccionado = 0; // 0 Para registrar cuando se selecciona una fila, guardar el id y asi actualizar la base de datos
	private JTable tabla;

	public PnlProveedor() {
		//CONFIGURACION DE LA VENTANA
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
		
		//PARTE SUPERIOR
		JPanel jpDatos = new JPanel(new BorderLayout(0, 10));
		
		//CONFIGURACION DE TITULO
		JLabel lblTitulo = new JLabel("Proveedores");
		lblTitulo.setFont(lblTitulo.getFont().deriveFont(20f));
		jpDatos.add(lblTitulo, BorderLayout.NORTH);
		
		//PANEL DE FORMULARIO
		JPanel jpFormulario = new JPanel(new GridLayout(4, 2, 8, 8));
		
		JLabel lblNit = new JLabel("NIT:");
		jpFormulario.add(lblNit);
		txtNit = new JTextField();
		jpFormulario.add(txtNit);
		
		JLabel lblRazonSocial = new JLabel("Razon Social:");
		jpFormulario.add(lblRazonSocial);
		txtRazonSocial = new JTextField();
		jpFormulario.add(txtRazonSocial);
		
		JLabel lblTelefono = new JLabel("Telefono:");
		jpFormulario.add(lblTelefono);
		txtTelefono = new JTextField();
		jpFormulario.add(txtTelefono);
		
		JLabel lblRubro = new JLabel("Rubro:");
		jpFormulario.add(lblRubro);
		txtRubro = new JTextField();
		jpFormulario.add(txtRubro);
		jpDatos.add(jpFormulario, BorderLayout.CENTER);

		//PANEL BOTONES
		JPanel jpBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
				
		JButton btnGuardar = new JButton("Guardar");
		btnGuardar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				guardar();
			}
		});
		jpBotones.add(btnGuardar);
				
				
		JButton btnEditar = new JButton("Editar");
		btnEditar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editar();
			}
		});
		jpBotones.add(btnEditar);
				
				
		JButton btnListar = new JButton("Listar");
		btnListar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cargarTabla();
			}
		});
		jpBotones.add(btnListar);
				
		jpDatos.add(jpBotones, BorderLayout.SOUTH);
		add(jpDatos, BorderLayout.NORTH);
		
		//CONFIGURACION LISTADO
		
		JScrollPane spListado = new JScrollPane(tabla);
		add(spListado, BorderLayout.CENTER);
		
		tabla = new JTable();
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //SINGLE_SELECTION permite que se seleccione solo una fila
		spListado.setViewportView(tabla);
		
		// Hacer que al dar clic en una fila sus datos pasen al formulario
		tabla.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) { //Evita que la funcion se dispare dos veces
				int fila = tabla.getSelectedRow();
				idSeleccionado = (int) tabla.getValueAt(fila, 0); //Se lee la columna 0, osea la del ID y se guarda en idSeleccionado
				txtNit.setText(texto(fila, 1)); //Convierte los el Object devuelto en JTable y lo convierte en String junto con (fila 2,3,4) y lo pega en txt
				txtRazonSocial.setText(texto(fila, 2));
				txtTelefono.setText(texto(fila, 3));
				txtRubro.setText(texto(fila, 4));
			}
		});
	}

	// Devuelve el valor de la celda como texto ("" si es NULL)
	private String texto(int fila, int columna) {
		Object v = tabla.getValueAt(fila, columna);
		return v == null ? "" : v.toString();
	}

	// Pide la lista a la capa Logica (Proveedores.listarTodas) y la convierte en filas para el JTable
	private void cargarTabla() {
		String[] columnas = { "ID", "NIT", "Razón social", "Teléfono", "Rubro" };
		DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;  // la tabla es solo de lectura
			}
		};
		try {
			ArrayList<Proveedor> lista = Proveedor.listarTodos();
			for (Proveedor p : lista) {
				modelo.addRow(new Object[] { p.getIdProveedor(), p.getNit(), p.getRazonSocial(), p.getTelefono(),
						p.getRubro() });
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se pudo cargar la lista: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
		tabla.setModel(modelo);
	}
	
	//Se usa p.registrar
	private void guardar() {
		try {
			// El constructor valida NIT y razón social (IllegalArgumentException)
			Proveedor p = new Proveedor(txtNit.getText(), txtRazonSocial.getText(), txtTelefono.getText(),
					txtRubro.getText());
			p.registrar();
			JOptionPane.showMessageDialog(this, "Proveedor guardado.");
			limpiar();
			cargarTabla();
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
		} catch (SQLIntegrityConstraintViolationException ex) {
			JOptionPane.showMessageDialog(this, "Ya existe un proveedor con ese NIT.", "Error",
					JOptionPane.ERROR_MESSAGE);
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void editar() {
		if (idSeleccionado == 0) {
			JOptionPane.showMessageDialog(this, "Primero selecciona una fila de la tabla.", "Validación",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			Proveedor p = new Proveedor(idSeleccionado, txtNit.getText(), txtRazonSocial.getText(),
					txtTelefono.getText(), txtRubro.getText());
			p.editar();
			JOptionPane.showMessageDialog(this, "Proveedor actualizado.");
			limpiar();
			cargarTabla();
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
		} catch (SQLIntegrityConstraintViolationException ex) {
			JOptionPane.showMessageDialog(this, "Ya existe un proveedor con ese NIT.", "Error",
					JOptionPane.ERROR_MESSAGE);
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se pudo actualizar: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void limpiar() {
		txtNit.setText("");
		txtRazonSocial.setText("");
		txtTelefono.setText("");
		txtRubro.setText("");
		idSeleccionado = 0;
		tabla.clearSelection();
		txtNit.requestFocus();
	}
}