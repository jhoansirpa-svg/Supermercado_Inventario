package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import Logica.Movimiento;
import Logica.Producto;

public class MovimientoDAO {
    // Cada DAO hijo indica cómo insertar su detalle usando la misma conexión.
    @FunctionalInterface
    interface RegistroDetalle {
        int insertar(Connection con) throws SQLException;
    }

    int registrar(Movimiento mov, RegistroDetalle detalle) throws SQLException {
        Producto producto = mov.getProducto();
        int idProducto = producto.getIdProducto();
        ProductoDAO productoDAO = new ProductoDAO();
        int idDetalle;
        int nuevoStock;

        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                // El stock de MySQL es la fuente de verdad, no el objeto en memoria.
                int stockActual = productoDAO.consultarStockBloqueado(con, idProducto);
                if ("ENTRADA".equals(mov.getTipo())) {
                    if (mov.getCantidad() > Integer.MAX_VALUE - stockActual) {
                        throw new IllegalArgumentException("La entrada supera el stock máximo representable.");
                    }
                    nuevoStock = stockActual + mov.getCantidad();
                } else if ("SALIDA".equals(mov.getTipo())) {
                    if (mov.getCantidad() > stockActual) {
                        throw new IllegalArgumentException("Stock insuficiente. Disponible: " + stockActual);
                    }
                    nuevoStock = stockActual - mov.getCantidad();
                } else {
                    throw new IllegalArgumentException("Tipo de movimiento inválido.");
                }

                idDetalle = detalle.insertar(con);
                productoDAO.actualizarStock(con, idProducto, nuevoStock);
                insertarHistorial(con, mov, nuevoStock);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
            // Solo sincronizamos el objeto después de confirmar todos los cambios.
            producto.setStockActual(nuevoStock);
        }
        return idDetalle;
    }

    private void insertarHistorial(Connection con, Movimiento mov, int stockResultante) throws SQLException {
        String sql = "INSERT INTO movimiento (tipo_movimiento, cantidad, stock_resultante, fecha, id_producto) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mov.getTipo());
            ps.setInt(2, mov.getCantidad());
            ps.setInt(3, stockResultante);
            ps.setTimestamp(4, Timestamp.valueOf(mov.getFecha()));
            ps.setInt(5, mov.getProducto().getIdProducto());
            ps.executeUpdate();
        }
    }

    // Una fila del Kardex guarda el stock histórico, distinto al stock actual del producto.
    public record Registro(int idMovimiento, String tipoMovimiento, int cantidad,
                           int stockResultante, LocalDateTime fecha, Producto producto) { }

    public ArrayList<Registro> listar() throws SQLException {
        return consultar(null);
    }

    public ArrayList<Registro> listarPorProducto(int idProducto) throws SQLException {
        ProductoDAO.validarId(idProducto);
        return consultar(idProducto);
    }

    private ArrayList<Registro> consultar(Integer idProducto) throws SQLException {
        ArrayList<Registro> lista = new ArrayList<>();
        String sql = "SELECT m.id_movimiento, m.tipo_movimiento, m.cantidad, m.stock_resultante, m.fecha, "
                + ProductoDAO.COLUMNAS + " FROM movimiento m INNER JOIN producto p ON m.id_producto = p.id_producto"
                + ProductoDAO.RELACIONES + (idProducto == null ? "" : "WHERE m.id_producto = ? ")
                + "ORDER BY m.fecha DESC, m.id_movimiento DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idProducto != null) ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Registro(rs.getInt("id_movimiento"), rs.getString("tipo_movimiento"),
                            rs.getInt("cantidad"), rs.getInt("stock_resultante"),
                            rs.getTimestamp("fecha").toLocalDateTime(), ProductoDAO.leerProducto(rs)));
                }
            }
        }
        return lista;
    }
}
