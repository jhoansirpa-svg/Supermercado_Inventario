package Logica;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import Datos.ConexionBD;

public class ReporteSalida extends Reporte {
    private int totalRegistros;
    private int totalUnidadesRetiradas;

    private static final String[] COLUMNAS_SALIDA = {
        "ID Salida", "Fecha", "Código", "Producto", "Categoría", "Cantidad", "Motivo"
    };

    public ReporteSalida() {
        super("Reporte de Salidas de Inventario", COLUMNAS_SALIDA);
    }

    public ReporteSalida(LocalDate fechaInicio, LocalDate fechaFin) {
        super("Reporte de Salidas de Inventario", COLUMNAS_SALIDA, fechaInicio, fechaFin);
    }

    @Override
    public void generar() throws SQLException {
        datos.clear();
        totalRegistros = 0;
        totalUnidadesRetiradas = 0;
        this.fechaGeneracion = LocalDateTime.now();

        boolean filtrarFechas = (fechaInicio != null && fechaFin != null);

        StringBuilder sql = new StringBuilder(
            "SELECT s.id_salida, " +
            "       DATE_FORMAT(s.fecha, '%Y-%m-%d %H:%i') AS fecha_fmt, " +
            "       p.codigo, " +
            "       p.nombre AS producto, " +
            "       c.nombre AS categoria, " +
            "       s.cantidad, " +
            "       COALESCE(s.motivo, '') AS motivo " +
            "FROM salida s " +
            "INNER JOIN producto p ON s.id_producto = p.id_producto " +
            "INNER JOIN categoria c ON p.id_categoria = c.id_categoria "
        );

        if (filtrarFechas) {
            sql.append("WHERE DATE(s.fecha) BETWEEN ? AND ? ");
        }
        sql.append("ORDER BY s.fecha DESC, s.id_salida DESC");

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
                        String.valueOf(rs.getInt("id_salida")),
                        rs.getString("fecha_fmt"),
                        rs.getString("codigo"),
                        rs.getString("producto"),
                        rs.getString("categoria"),
                        String.valueOf(cantidad),
                        rs.getString("motivo")
                    };
                    datos.add(fila);
                    totalRegistros++;
                    totalUnidadesRetiradas += cantidad;
                }
            }
        }
    }

    @Override
    public String obtenerResumen() {
        return "Total de registros de salida: " + totalRegistros +
               " | Total de unidades retiradas: " + totalUnidadesRetiradas;
    }

    public int getTotalRegistros() { return totalRegistros; }
    public int getTotalUnidadesRetiradas() { return totalUnidadesRetiradas; }
}