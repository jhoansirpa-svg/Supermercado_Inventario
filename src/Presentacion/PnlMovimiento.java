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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import Datos.MovimientoDAO;
import Logica.Entrada;
import Logica.Producto;
import Logica.Proveedor;
import Logica.Salida;

public class PnlMovimiento extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JComboBox<String> cmbTipo;
    private JComboBox<Producto> cmbProducto;
    private JComboBox<Proveedor> cmbProveedor;
    private JLabel lblStockInfo;
    private JLabel lblDetalle;
    private JTextField txtCantidad;
    private JTextField txtDetalle;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PnlMovimiento() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblTitulo = new JLabel("REGISTRO DE ENTRADAS Y SALIDAS (KARDEX)");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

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
        pnl.setBorder(BorderFactory.createTitledBorder("Nuevo Movimiento"));

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipo = new JComboBox<>(new String[] { "ENTRADA", "SALIDA" });
        cmbProducto = new JComboBox<>();
        cmbProveedor = new JComboBox<>();
        lblStockInfo = new JLabel("Stock actual: -");
        lblStockInfo.setFont(new Font("Tahoma", Font.BOLD, 12));
        txtCantidad = new JTextField(10);
        lblDetalle = new JLabel("Observación:");
        txtDetalle = new JTextField(20);

        cmbTipo.addActionListener(e -> actualizarModoTipo());
        cmbProducto.addActionListener(e -> actualizarInfoProducto());

        // Fila 0: Tipo y Producto
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        grid.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35;
        grid.add(cmbTipo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        grid.add(new JLabel("Producto:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.65;
        grid.add(cmbProducto, gbc);

        // Fila 1: Cantidad y Stock disponible
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        grid.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35;
        grid.add(txtCantidad, gbc);

        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.65;
        grid.add(lblStockInfo, gbc);
        gbc.gridwidth = 1;

        // Fila 2: Proveedor (solo Entrada) y Observación/Motivo
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        grid.add(new JLabel("Proveedor:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35;
        grid.add(cmbProveedor, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        grid.add(lblDetalle, gbc);
        gbc.gridx = 3; gbc.weightx = 0.65;
        grid.add(txtDetalle, gbc);

        pnl.add(grid, BorderLayout.CENTER);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRegistrar = new JButton("Registrar Movimiento");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnActualizar = new JButton("Actualizar");

        btnRegistrar.addActionListener(e -> registrarMovimiento());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnActualizar.addActionListener(e -> recargarDatos());

        pnlBotones.add(btnRegistrar);
        pnlBotones.add(btnLimpiar);
        pnlBotones.add(btnActualizar);

        pnl.add(pnlBotones, BorderLayout.SOUTH);
        actualizarModoTipo();
        return pnl;
    }

    private JScrollPane crearPanelTabla() {
        String[] columnas = { "ID", "Fecha", "Tipo", "Producto", "Cantidad", "Stock Resultante" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);

        // Colorear suavemente según tipo de movimiento
        DefaultTableCellRenderer tipoRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    Object tipo = table.getValueAt(row, 2);
                    if ("ENTRADA".equals(tipo)) {
                        c.setBackground(new Color(228, 246, 228));
                        c.setForeground(new Color(20, 100, 30));
                    } else if ("SALIDA".equals(tipo)) {
                        c.setBackground(new Color(255, 232, 224));
                        c.setForeground(new Color(165, 35, 25));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(tipoRenderer);
        }

        return new JScrollPane(tabla);
    }

    private void actualizarModoTipo() {
        boolean esEntrada = "ENTRADA".equals(cmbTipo.getSelectedItem());
        cmbProveedor.setEnabled(esEntrada);
        lblDetalle.setText(esEntrada ? "Observación:" : "Motivo:");
    }

    private void actualizarInfoProducto() {
        Producto p = (Producto) cmbProducto.getSelectedItem();
        if (p == null) {
            lblStockInfo.setText("Stock actual: -");
            return;
        }
        String estado = p.requiereReposicion() ? " [STOCK BAJO]" : "";
        lblStockInfo.setText("Stock actual: " + p.getStockActual() + " | Mínimo: " + p.getStockMinimo() + estado);
        lblStockInfo.setForeground(p.requiereReposicion() ? new Color(180, 30, 30) : new Color(30, 90, 40));

        // Preseleccionar el proveedor principal del producto
        int idProv = p.getProveedor().getIdProveedor();
        for (int i = 0; i < cmbProveedor.getItemCount(); i++) {
            if (cmbProveedor.getItemAt(i).getIdProveedor() == idProv) {
                cmbProveedor.setSelectedIndex(i);
                break;
            }
        }
    }

    public void recargarDatos() {
        cargarCombos();
        cargarHistorial();
    }

    private void cargarCombos() {
        try {
            cmbProveedor.removeAllItems();
            for (Proveedor prov : Proveedor.listarTodos()) {
                cmbProveedor.addItem(prov);
            }

            cmbProducto.removeAllItems();
            for (Producto prod : Producto.listarTodos()) {
                cmbProducto.addItem(prod);
            }
            actualizarInfoProducto();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos/proveedores: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarHistorial() {
        try {
            ArrayList<MovimientoDAO.Registro> registros = new MovimientoDAO().listar();
            modeloTabla.setRowCount(0);
            for (MovimientoDAO.Registro reg : registros) {
                modeloTabla.addRow(new Object[] {
                    reg.idMovimiento(),
                    reg.fecha().format(FORMATO_FECHA),
                    reg.tipoMovimiento(),
                    reg.producto().getCodigo() + " - " + reg.producto().getNombre(),
                    reg.cantidad(),
                    reg.stockResultante()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar historial de movimientos: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarMovimiento() {
        Producto prod = (Producto) cmbProducto.getSelectedItem();
        if (prod == null) {
            JOptionPane.showMessageDialog(this, "Primero debes registrar al menos un producto.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String detalle = txtDetalle.getText();
            boolean esEntrada = "ENTRADA".equals(cmbTipo.getSelectedItem());

            if (esEntrada) {
                Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();
                Entrada entrada = new Entrada(LocalDateTime.now(), cantidad, prod, prov, detalle);
                entrada.registrar();
                JOptionPane.showMessageDialog(this, "Entrada registrada. Nuevo stock: " + prod.getStockActual());
            } else {
                Salida salida = new Salida(LocalDateTime.now(), cantidad, prod, detalle);
                salida.registrar();
                JOptionPane.showMessageDialog(this, "Salida registrada. Nuevo stock: " + prod.getStockActual());
            }

            limpiarFormulario();
            recargarDatos();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero positivo.",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al registrar movimiento: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        txtCantidad.setText("");
        txtDetalle.setText("");
    }
}