package Presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.Beans;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import Logica.Categoria;
import Logica.Producto;
import Logica.Proveedor;

public class PnlProducto extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtStockActual;
    private JTextField txtStockMinimo;
    private JComboBox<Categoria> cmbCategoria;
    private JComboBox<Proveedor> cmbProveedor;
    private JCheckBox chkSoloStockBajo;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private int idProductoSeleccionado = 0;
    private int stockActualSeleccionado = 0;

    public PnlProducto() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Título superior
        JLabel lblTitulo = new JLabel("GESTIÓN DE PRODUCTOS");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel central: formulario arriba + tabla abajo
        JPanel pnlCentro = new JPanel(new BorderLayout(10, 10));
        pnlCentro.add(crearPanelFormulario(), BorderLayout.NORTH);
        pnlCentro.add(crearPanelTabla(), BorderLayout.CENTER);
        add(pnlCentro, BorderLayout.CENTER);

        if (!Beans.isDesignTime()) {
            recargarDatos();
        }
    }

    private JPanel crearPanelFormulario() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodigo = new JTextField(14);
        txtNombre = new JTextField(18);
        txtStockActual = new JTextField(10);
        txtStockMinimo = new JTextField(10);
        cmbCategoria = new JComboBox<>();
        cmbProveedor = new JComboBox<>();

        // Fila 0: Código y Nombre
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        grid.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        grid.add(txtCodigo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        grid.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        grid.add(txtNombre, gbc);

        // Fila 1: Stock Actual y Stock Mínimo
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        grid.add(new JLabel("Stock Inicial:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        grid.add(txtStockActual, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        grid.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        grid.add(txtStockMinimo, gbc);

        // Fila 2: Categoría y Proveedor
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        grid.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        grid.add(cmbCategoria, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        grid.add(new JLabel("Proveedor:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.6;
        grid.add(cmbProveedor, gbc);

        pnl.add(grid, BorderLayout.CENTER);

        // Botonera de acciones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEditar = new JButton("Editar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnActualizar = new JButton("Actualizar");
        chkSoloStockBajo = new JCheckBox("Mostrar solo stock bajo");

        btnGuardar.addActionListener(e -> guardarProducto());
        btnEditar.addActionListener(e -> editarProducto());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnActualizar.addActionListener(e -> recargarDatos());
        chkSoloStockBajo.addActionListener(e -> cargarTabla());

        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnEditar);
        pnlBotones.add(btnLimpiar);
        pnlBotones.add(btnActualizar);
        pnlBotones.add(chkSoloStockBajo);

        pnl.add(pnlBotones, BorderLayout.SOUTH);
        return pnl;
    }

    private JScrollPane crearPanelTabla() {
        String[] columnas = { "ID", "Código", "Nombre", "Stock Actual", "Stock Mínimo", "Categoría", "Proveedor", "Estado" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);

        // Resaltar filas con stock bajo (stockActual <= stockMinimo)
        DefaultTableCellRenderer alertaRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    boolean stockBajo = row < listaProductos.size() && listaProductos.get(row).requiereReposicion();
                    if (stockBajo) {
                        c.setBackground(new Color(255, 224, 214));
                        c.setForeground(new Color(165, 25, 25));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(alertaRenderer);
        }

        // Al seleccionar una fila, cargar datos al formulario para editar
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });

        return new JScrollPane(tabla);
    }

    public void recargarDatos() {
        cargarCombos();
        cargarTabla();
    }

    private void cargarCombos() {
        try {
            cmbCategoria.removeAllItems();
            for (Categoria cat : Categoria.listarTodas()) {
                cmbCategoria.addItem(cat);
            }

            cmbProveedor.removeAllItems();
            for (Proveedor prov : Proveedor.listarTodos()) {
                cmbProveedor.addItem(prov);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar categorías/proveedores: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarTabla() {
        try {
            listaProductos = chkSoloStockBajo.isSelected()
                    ? Producto.listarParaReposicion()
                    : Producto.listarTodos();

            modeloTabla.setRowCount(0);
            for (Producto p : listaProductos) {
                modeloTabla.addRow(new Object[] {
                    p.getIdProducto(),
                    p.getCodigo(),
                    p.getNombre(),
                    p.getStockActual(),
                    p.getStockMinimo(),
                    p.getCategoria().getNombre(),
                    p.getProveedor().getRazonSocial(),
                    p.requiereReposicion() ? "REPONER" : "OK"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al listar productos: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= listaProductos.size()) {
            return;
        }
        Producto p = listaProductos.get(fila);
        idProductoSeleccionado = p.getIdProducto();
        stockActualSeleccionado = p.getStockActual();

        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtStockActual.setText(String.valueOf(p.getStockActual()));
        txtStockActual.setEnabled(false); // El stock solo cambia mediante Entradas/Salidas
        txtStockMinimo.setText(String.valueOf(p.getStockMinimo()));

        seleccionarCategoriaPorId(p.getCategoria().getIdCategoria());
        seleccionarProveedorPorId(p.getProveedor().getIdProveedor());
    }

    private void seleccionarCategoriaPorId(int idCategoria) {
        for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
            if (cmbCategoria.getItemAt(i).getIdCategoria() == idCategoria) {
                cmbCategoria.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarProveedorPorId(int idProveedor) {
        for (int i = 0; i < cmbProveedor.getItemCount(); i++) {
            if (cmbProveedor.getItemAt(i).getIdProveedor() == idProveedor) {
                cmbProveedor.setSelectedIndex(i);
                return;
            }
        }
    }

    private void guardarProducto() {
        if (idProductoSeleccionado != 0) {
            JOptionPane.showMessageDialog(this,
                    "Hay un producto seleccionado. Usa 'Editar' para actualizarlo o 'Limpiar' para crear uno nuevo.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int stockActual = Integer.parseInt(txtStockActual.getText().trim());
            int stockMinimo = Integer.parseInt(txtStockMinimo.getText().trim());
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();

            Producto prod = new Producto(txtCodigo.getText(), txtNombre.getText(), stockActual, stockMinimo, cat, prov);
            prod.registrar();

            JOptionPane.showMessageDialog(this, "Producto registrado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stock inicial y stock mínimo deben ser números enteros.",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar producto (verifica que el código no esté repetido):\n" + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarProducto() {
        if (idProductoSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un producto de la tabla para editar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int stockMinimo = Integer.parseInt(txtStockMinimo.getText().trim());
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();

            Producto prod = new Producto(idProductoSeleccionado, txtCodigo.getText(), txtNombre.getText(),
                    stockActualSeleccionado, stockMinimo, cat, prov);
            prod.editar();

            JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El stock mínimo debe ser un número entero.",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al editar producto: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        idProductoSeleccionado = 0;
        stockActualSeleccionado = 0;
        txtCodigo.setText("");
        txtNombre.setText("");
        txtStockActual.setText("");
        txtStockActual.setEnabled(true);
        txtStockMinimo.setText("");
        tabla.clearSelection();
    }
}