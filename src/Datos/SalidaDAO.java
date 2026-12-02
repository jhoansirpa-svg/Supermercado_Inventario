package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import Logica.Salida;

public class SalidaDAO {
    public void insertar(Salida salida) throws SQLException {
        if (salida == null || salida.getIdSalida() != 0) {
            throw new IllegalArgumentException("Selecciona una salida nueva.");
        }
        // MovimientoDAO comprueba el stock real dentro de la transacción.
        int id = new MovimientoDAO().registrar(salida, con -> insertarDetalle(con, salida));
        salida.setIdSalida(id);
    }

    private int insertarDetalle(Connection con, Salida salida) throws SQLException {
        String sql = "INSERT INTO salida (fecha, cantidad, motivo, id_producto) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(salida.getFecha()));
            ps.setInt(2, salida.getCantidad());
            ps.setString(3, salida.getMotivo());
            ps.setInt(4, salida.getProducto().getIdProducto());
            ps.executeUpdate();
            return ProductoDAO.obtenerId(ps);
        }
    }

    public ArrayList<Salida> listar() throws SQLException {
        ArrayList<Salida> lista = new ArrayList<>();
        String sql = "SELECT s.id_salida, s.fecha, s.cantidad, s.motivo, " + ProductoDAO.COLUMNAS
                + " FROM salida s INNER JOIN producto p ON s.id_producto = p.id_producto"
                + ProductoDAO.RELACIONES + "ORDER BY s.fecha DESC, s.id_salida DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Salida(rs.getInt("id_salida"), rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getInt("cantidad"), ProductoDAO.leerProducto(rs), rs.getString("motivo")));
            }
        }
        return lista;
    }
}
