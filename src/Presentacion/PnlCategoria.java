package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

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

import Logica.Categoria;

public class PnlCategoria extends JPanel {
	private static final long serialVersionUID = 1L;
	
	//ATRIBUTOS DE CLASE/VARIABLES
	private JTextField txtNombre;
	private JTextField txtDescripcion;
	private int idSeleccionado = 0; // 0 Para registrar cuando se selecciona una fila, guardar el id y asi actualizar la base de datos
	private JTable tabla;

	public PnlCategoria() {
		//CONFIGURACION DE LA VENTANA
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		//PARTE SUPERIOR
		JPanel jpDatos = new JPanel(new BorderLayout(0, 10));

		//CONFIGURACION DE TITULO
		JLabel lblTitulo = new JLabel("Categorias");
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
		jpDatos.add(lblTitulo, BorderLayout.NORTH);
		
		//PANEL DE FORMULARIO
		JPanel jpFormulario = new JPanel(new GridLayout(2, 2, 8, 8));
		
		JLabel lblNombre = new JLabel("Nombre:");
		jpFormulario.add(lblNombre);
		txtNombre = new JTextField();
		jpFormulario.add(txtNombre);
		
		JLabel lblDescripcion = new JLabel("Descripcion:");
		jpFormulario.add(lblDescripcion);
		txtDescripcion = new JTextField();
		jpFormulario.add(txtDescripcion);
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
		JScrollPane spListado = new JScrollPane();
		add(spListado, BorderLayout.CENTER);
		
		tabla = new JTable();
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //SINGLE_SELECTION permite que se seleccione solo una fila
		spListado.setViewportView(tabla);

		// Hacer que al dar clic en una fila sus datos pasen al formulario
		tabla.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) { //Evita que la funcion se dispare dos veces
				int fila = tabla.getSelectedRow();
				idSeleccionado = (int) tabla.getValueAt(fila, 0); //Se lee la columna 0, osea la del ID y se guarda en idSeleccionado
				txtNombre.setText(String.valueOf(tabla.getValueAt(fila, 1))); //Convierte los el Object devuelto en JTable y lo convierte en String junto con (descripcion fila 2) y lo pega en txt
				Object desc = tabla.getValueAt(fila, 2);
				txtDescripcion.setText(desc == null ? "" : desc.toString());
			}
		});
	}

	// Pide la lista a la capa Logica (Categori.listarTodas) y la convierte en filas para el JTable
	private void cargarTabla() {
		String[] columnas = { "ID", "Nombre", "Descripción" };
		DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // la tabla es solo de lectura
			}
		};
		try {
			ArrayList<Categoria> lista = Categoria.listarTodas();
			for (Categoria c : lista) {
				modelo.addRow(new Object[] { c.getIdCategoria(), c.getNombre(), c.getDescripcion() });
			}
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se pudo cargar la lista: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
		tabla.setModel(modelo);
	}
	//Se usa c.registrar
	private void guardar() {
		try {
			// El constructor valida el nombre y lanza IllegalArgumentException si está vacío
			Categoria c = new Categoria(txtNombre.getText(), txtDescripcion.getText());
			c.registrar();
			JOptionPane.showMessageDialog(this, "Categoría guardada.");
			limpiar();
			cargarTabla();
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
		} catch (SQLIntegrityConstraintViolationException ex) {
			JOptionPane.showMessageDialog(this, "Ya existe una categoría con ese nombre.", "Error",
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
			// Este constructor lleva el id, es el que usa editar()
			Categoria c = new Categoria(idSeleccionado, txtNombre.getText(), txtDescripcion.getText());
			c.editar();
			JOptionPane.showMessageDialog(this, "Categoría actualizada.");
			limpiar();
			cargarTabla();
		} catch (IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
		} catch (SQLIntegrityConstraintViolationException ex) {
			JOptionPane.showMessageDialog(this, "Ya existe una categoría con ese nombre.", "Error",
					JOptionPane.ERROR_MESSAGE);
		} catch (SQLException ex) {
			JOptionPane.showMessageDialog(this, "No se pudo actualizar: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void limpiar() {
		txtNombre.setText("");
		txtDescripcion.setText("");
		idSeleccionado = 0;
		tabla.clearSelection();
		txtNombre.requestFocus();
	}
}