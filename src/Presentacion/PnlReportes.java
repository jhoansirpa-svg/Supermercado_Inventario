package Presentacion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import Logica.ManejadorArchivos;
import Logica.Reporte;
import Logica.ReporteEntrada;
import Logica.ReporteSalida;

public class PnlReportes extends JPanel {

    private static final long serialVersionUID = 1L;

    private JComboBox<String> cmbTipoReporte;
    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblResumen;

    private Reporte reporteActual;

    public PnlReportes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblTitulo = new JLabel("REPORTES Y EXPORTACIÓN");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlCentro = new JPanel(new BorderLayout(10, 10));
        pnlCentro.add(crearPanelFiltros(), BorderLayout.NORTH);
        pnlCentro.add(crearPanelTabla(), BorderLayout.CENTER);
        add(pnlCentro, BorderLayout.CENTER);

        add(crearPanelExportacion(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelFiltros() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBorder(BorderFactory.createTitledBorder("Filtros del Reporte (deja fechas vacías para histórico completo)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipoReporte = new JComboBox<>(new String[] { "Entradas de Inventario", "Salidas de Inventario" });
        txtFechaInicio = new JTextField(10);
        txtFechaFin = new JTextField(10);
        txtFechaInicio.setToolTipText("Formato AAAA-MM-DD (ej. 2026-12-01)");
        txtFechaFin.setToolTipText("Formato AAAA-MM-DD (ej. 2026-12-31)");

        JButton btnGenerar = new JButton("Generar Reporte");
        btnGenerar.addActionListener(e -> generarReporte());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnl.add(new JLabel("Reporte:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        pnl.add(cmbTipoReporte, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnl.add(new JLabel("Inicio (AAAA-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        pnl.add(txtFechaInicio, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        pnl.add(new JLabel("Fin (AAAA-MM-DD):"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.25;
        pnl.add(txtFechaFin, gbc);

        gbc.gridx = 6; gbc.weightx = 0;
        pnl.add(btnGenerar, gbc);

        return pnl;
    }

    private JPanel crearPanelTabla() {
        JPanel pnl = new JPanel(new BorderLayout(5, 5));

        modeloTabla = new DefaultTableModel();
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        pnl.add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblResumen = new JLabel("Genera un reporte o abre un respaldo .bin para ver los resultados.");
        lblResumen.setFont(new Font("Tahoma", Font.BOLD, 12));
        pnl.add(lblResumen, BorderLayout.SOUTH);

        return pnl;
    }

    private JPanel crearPanelExportacion() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        JButton btnTxt = new JButton("Exportar .TXT");
        JButton btnCsv = new JButton("Exportar .CSV (Excel)");
        JButton btnBin = new JButton("Respaldar .BIN");
        JButton btnAbrirBin = new JButton("Abrir Respaldo .BIN");

        btnTxt.addActionListener(e -> exportar("txt"));
        btnCsv.addActionListener(e -> exportar("csv"));
        btnBin.addActionListener(e -> exportar("bin"));
        btnAbrirBin.addActionListener(e -> abrirRespaldoBin());

        pnl.add(btnTxt);
        pnl.add(btnCsv);
        pnl.add(btnBin);
        pnl.add(btnAbrirBin);
        return pnl;
    }

    public void recargarDatos() {
        if (reporteActual != null) {
            generarReporte();
        }
    }

    private void generarReporte() {
        String strInicio = txtFechaInicio.getText().trim();
        String strFin = txtFechaFin.getText().trim();

        if (strInicio.isEmpty() != strFin.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingresa ambas fechas (Inicio y Fin) o deja las dos vacías para el histórico completo.",
                    "Fechas incompletas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean esEntrada = cmbTipoReporte.getSelectedIndex() == 0;
            Reporte rep;

            if (strInicio.isEmpty()) {
                rep = esEntrada ? new ReporteEntrada() : new ReporteSalida();
            } else {
                LocalDate inicio = LocalDate.parse(strInicio);
                LocalDate fin = LocalDate.parse(strFin);
                rep = esEntrada ? new ReporteEntrada(inicio, fin) : new ReporteSalida(inicio, fin);
            }

            rep.generar();
            mostrarReporte(rep);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Usa AAAA-MM-DD (ejemplo: 2026-12-04).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte: " + e.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarReporte(Reporte rep) {
        this.reporteActual = rep;
        modeloTabla = new DefaultTableModel(rep.getColumnas(), 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (String[] fila : rep.getDatos()) {
            modeloTabla.addRow(fila);
        }
        tabla.setModel(modeloTabla);
        lblResumen.setText(rep.getTitulo() + "  |  " + rep.obtenerResumen());
    }

    private void exportar(String formato) {
        if (reporteActual == null) {
            JOptionPane.showMessageDialog(this, "Primero genera un reporte antes de exportar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            File archivo = ManejadorArchivos.seleccionarYExportar(this, reporteActual, formato);
            if (archivo != null) {
                JOptionPane.showMessageDialog(this, "Archivo guardado en:\n" + archivo.getAbsolutePath());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al exportar archivo: " + e.getMessage(),
                    "Error de archivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirRespaldoBin() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir respaldo binario (.bin)");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo binario de datos (*.bin)", "bin"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Reporte rep = ManejadorArchivos.leerBIN(chooser.getSelectedFile());
                mostrarReporte(rep);
                JOptionPane.showMessageDialog(this, "Respaldo cargado correctamente.");
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(this, "No se pudo leer el respaldo binario: " + e.getMessage(),
                        "Error de lectura", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}