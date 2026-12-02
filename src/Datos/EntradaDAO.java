package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import Logica.Entrada;
import Logica.Proveedor;

public class EntradaDAO {
    public void insertar(Entrada entrada) throws SQLException {
        if (entrada == null || entrada.getIdEntrada() != 0) {
            throw new IllegalArgumentException("Selecciona una entrada nueva.");
        }
        if (entrada.getProveedor().getIdProveedor() <= 0) {
            throw new IllegalArgumentException("Selecciona un proveedor registrado.");
        }
        int id = new MovimientoDAO().registrar(entrada, con -> insertarDetalle(con, entrada));
        entrada.setIdEntrada(id);
    }

    private int insertarDetalle(Connection con, Entrada entrada) throws SQLException {
        String sql = "INSERT INTO entrada (fecha, cantidad, observacion, id_producto, id_proveedor) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(entrada.getFecha()));
            ps.setInt(2, entrada.getCantidad());
            ps.setString(3, entrada.getObservacion());
            ps.setInt(4, entrada.getProducto().getIdProducto());
            ps.setInt(5, entrada.getProveedor().getIdProveedor());
            ps.executeUpdate();
            return ProductoDAO.obtenerId(ps);
        }
    }

    public ArrayList<Entrada> listar() throws SQLException {
        ArrayList<Entrada> lista = new ArrayList<>();
        String sql = "SELECT e.id_entrada, e.fecha, e.cantidad, e.observacion, "
                + "pe.id_proveedor AS entrada_proveedor, pe.nit AS entrada_nit, "
                + "pe.razon_social AS entrada_razon, pe.telefono AS entrada_telefono, pe.rubro AS entrada_rubro, "
                + ProductoDAO.COLUMNAS + " FROM entrada e INNER JOIN producto p ON e.id_producto = p.id_producto"
                + ProductoDAO.RELACIONES + "INNER JOIN proveedor pe ON e.id_proveedor = pe.id_proveedor "
                + "ORDER BY e.fecha DESC, e.id_entrada DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor proveedor = new Proveedor(rs.getInt("entrada_proveedor"), rs.getString("entrada_nit"),
                        rs.getString("entrada_razon"), rs.getString("entrada_telefono"), rs.getString("entrada_rubro"));
                lista.add(new Entrada(rs.getInt("id_entrada"), rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getInt("cantidad"), ProductoDAO.leerProducto(rs), proveedor, rs.getString("observacion")));
            }
        }
        return lista;
    }
}
