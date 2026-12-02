package Logica;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import Datos.ConexionBD;

public class ReporteEntrada extends Reporte {
    private int totalRegistros;
    private int totalUnidadesIngresadas;

    private static final String[] COLUMNAS_ENTRADA = {
        "ID Entrada", "Fecha", "Código", "Producto", "Categoría", "Proveedor", "Cantidad", "Observación"
    };

    public ReporteEntrada() {
        super("Reporte de Entradas de Inventario", COLUMNAS_ENTRADA);
    }

    public ReporteEntrada(LocalDate fechaInicio, LocalDate fechaFin) {
        super("Reporte de Entradas de Inventario", COLUMNAS_ENTRADA, fechaInicio, fechaFin);
    }

    @Override
    public void generar() throws SQLException {
        datos.clear();
        totalRegistros = 0;
        totalUnidadesIngresadas = 0;
        this.fechaGeneracion = LocalDateTime.now();

        boolean filtrarFechas = (fechaInicio != null && fechaFin != null);

        StringBuilder sql = new StringBuilder(
            "SELECT e.id_entrada, " +
            "       DATE_FORMAT(e.fecha, '%Y-%m-%d %H:%i') AS fecha_fmt, " +
            "       p.codigo, " +
            "       p.nombre AS producto, " +
            "       c.nombre AS categoria, " +
            "       pr.razon_social AS proveedor, " +
            "       e.cantidad, " +
            "       COALESCE(e.observacion, '') AS observacion " +
            "FROM entrada e " +
            "INNER JOIN producto p ON e.id_producto = p.id_producto " +
            "INNER JOIN categoria c ON p.id_categoria = c.id_categoria " +
            "INNER JOIN proveedor pr ON e.id_proveedor = pr.id_proveedor "
        );

        if (filtrarFechas) {
            sql.append("WHERE DATE(e.fecha) BETWEEN ? AND ? ");
        }
        sql.append("ORDER BY e.fecha DESC, e.id_entrada DESC");

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (filtrarFechas) {
                ps.setDate(1, Date.valueOf(fechaInicio));
                ps.setDate(2, Date.valueOf(fechaFin));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int cantidad = rs.getInt("cantidad");
                    String[] fila = new String[] {
                        String.valueOf(rs.getInt("id_entrada")),
                        rs.getString("fecha_fmt"),
                        rs.getString("codigo"),
                        rs.getString("producto"),
                        rs.getString("categoria"),
                        rs.getString("proveedor"),
                        String.valueOf(cantidad),
                        rs.getString("observacion")
                    };
                    datos.add(fila);
                    totalRegistros++;
                    totalUnidadesIngresadas += cantidad;
                }
            }
        }
    }

    @Override
    public String obtenerResumen() {
        return "Total de registros de entrada: " + totalRegistros +
               " | Total de unidades ingresadas: " + totalUnidadesIngresadas;
    }

    public int getTotalRegistros() { return totalRegistros; }
    public int getTotalUnidadesIngresadas() { return totalUnidadesIngresadas; }
}