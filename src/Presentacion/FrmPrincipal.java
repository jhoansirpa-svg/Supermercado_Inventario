package Presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.SystemColor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class FrmPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private CardLayout cl_jpcontenedor = new CardLayout();
    private JPanel jpcontenedor = new JPanel(cl_jpcontenedor);

    private PnlCategoria pnlCategoria;
    private PnlProveedor pnlProveedor;
    private PnlProducto pnlProducto;
    private PnlMovimiento pnlMovimiento;
    private PnlReportes pnlReportes;

    public FrmPrincipal() {
        // Configuración de la ventana
        setTitle("Gestión de Inventario - Supermercado");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(0, 0));

        // Configuración de título superior
        JPanel jpTitulo = new JPanel();
        jpTitulo.setBackground(SystemColor.inactiveCaption);
        jpTitulo.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 8));
        getContentPane().add(jpTitulo, BorderLayout.NORTH);

        JLabel lblTitulo = new JLabel("Programa de Gestión de Inventario en Supermercado");
        lblTitulo.setForeground(Color.BLACK);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 14));
        jpTitulo.add(lblTitulo);

        // Configuración de menú lateral
        JPanel jpMenu = new JPanel();
        jpMenu.setPreferredSize(new Dimension(160, 0));
        jpMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jpMenu.setLayout(new GridLayout(0, 1, 0, 10));
        getContentPane().add(jpMenu, BorderLayout.WEST);

        // Paneles centrales
        getContentPane().add(jpcontenedor, BorderLayout.CENTER);

        pnlCategoria = new PnlCategoria();
        pnlProveedor = new PnlProveedor();
        pnlProducto = new PnlProducto();
        pnlMovimiento = new PnlMovimiento();
        pnlReportes = new PnlReportes();

        jpcontenedor.add(pnlCategoria, "categoria");
        jpcontenedor.add(pnlProveedor, "proveedor");
        jpcontenedor.add(pnlProducto, "producto");
        jpcontenedor.add(pnlMovimiento, "movimiento");
        jpcontenedor.add(pnlReportes, "reportes");

        // Botones del menú
        JButton btnCategoria = new JButton("CATEGORÍA");
        btnCategoria.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnCategoria.addActionListener(e -> cl_jpcontenedor.show(jpcontenedor, "categoria"));
        jpMenu.add(btnCategoria);

        JButton btnProveedor = new JButton("PROVEEDOR");
        btnProveedor.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnProveedor.addActionListener(e -> cl_jpcontenedor.show(jpcontenedor, "proveedor"));
        jpMenu.add(btnProveedor);

        JButton btnProducto = new JButton("PRODUCTO");
        btnProducto.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnProducto.addActionListener(e -> {
            pnlProducto.recargarDatos();
            cl_jpcontenedor.show(jpcontenedor, "producto");
        });
        jpMenu.add(btnProducto);

        JButton btnMovimiento = new JButton("MOVIMIENTO");
        btnMovimiento.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnMovimiento.addActionListener(e -> {
            pnlMovimiento.recargarDatos();
            cl_jpcontenedor.show(jpcontenedor, "movimiento");
        });
        jpMenu.add(btnMovimiento);

        JButton btnReporte = new JButton("REPORTES");
        btnReporte.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnReporte.addActionListener(e -> cl_jpcontenedor.show(jpcontenedor, "reportes"));
        jpMenu.add(btnReporte);

        // Barra inferior para salir
        JPanel jpSalida = new JPanel();
        jpSalida.setBackground(SystemColor.activeCaption);
        getContentPane().add(jpSalida, BorderLayout.SOUTH);

        JButton btnCerrar = new JButton("Cerrar Programa");
        btnCerrar.addActionListener(e -> dispose());
        jpSalida.add(btnCerrar);
    }
}
