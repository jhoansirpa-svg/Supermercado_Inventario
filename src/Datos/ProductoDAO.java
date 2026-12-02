package Datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import Logica.Categoria;
import Logica.Producto;
import Logica.Proveedor;

public class ProductoDAO {
    // Columnas y relaciones compartidas por las consultas de entradas y salidas.
    static final String COLUMNAS = "p.id_producto, p.codigo, p.nombre AS nombre_producto, "
            + "p.stock_actual, p.stock_minimo, c.id_categoria, c.nombre AS nombre_categoria, "
            + "c.descripcion, pr.id_proveedor, pr.nit, pr.razon_social, pr.telefono, pr.rubro";
    static final String RELACIONES = " INNER JOIN categoria c ON p.id_categoria = c.id_categoria"
            + " INNER JOIN proveedor pr ON p.id_proveedor = pr.id_proveedor ";
    private static final String CONSULTA = "SELECT " + COLUMNAS + " FROM producto p" + RELACIONES;

    public void insertar(Producto prod) throws SQLException {
        validarRelaciones(prod);
        if (prod.getIdProducto() != 0) throw new IllegalArgumentException("El producto ya tiene un ID.");
        String sql = "INSERT INTO producto (codigo, nombre, stock_actual, stock_minimo, id_categoria, id_proveedor) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, prod.getCodigo());
            ps.setString(2, prod.getNombre());
            ps.setInt(3, prod.getStockActual());
            ps.setInt(4, prod.getStockMinimo());
            ps.setInt(5, prod.getCategoria().getIdCategoria());
            ps.setInt(6, prod.getProveedor().getIdProveedor());
            ps.executeUpdate();
            prod.setIdProducto(obtenerId(ps));
        }
    }

    public void actualizar(Producto prod) throws SQLException {
        validarRelaciones(prod);
        validarId(prod.getIdProducto());
        // No se edita stock_actual aquí: los cambios de inventario pasan por movimientos.
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, stock_minimo = ?, "
                + "id_categoria = ?, id_proveedor = ? WHERE id_producto = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prod.getCodigo());
            ps.setString(2, prod.getNombre());
            ps.setInt(3, prod.getStockMinimo());
            ps.setInt(4, prod.getCategoria().getIdCategoria());
            ps.setInt(5, prod.getProveedor().getIdProveedor());
            ps.setInt(6, prod.getIdProducto());
            if (ps.executeUpdate() == 0 && buscarPorId(prod.getIdProducto()) == null) {
                throw new SQLException("No existe el producto indicado.");
            }
        }
    }

    public ArrayList<Producto> listar() throws SQLException {
        return consultar(CONSULTA + "ORDER BY p.nombre, p.id_producto", null);
    }

    public ArrayList<Producto> listarPorCategoria(int idCategoria) throws SQLException {
        if (idCategoria <= 0) throw new IllegalArgumentException("ID de categoría inválido.");
        return consultar(CONSULTA + "WHERE p.id_categoria = ? ORDER BY p.nombre, p.id_producto", idCategoria);
    }

    public ArrayList<Producto> listarParaReposicion() throws SQLException {
        return consultar(CONSULTA + "WHERE p.stock_actual <= p.stock_minimo ORDER BY p.stock_actual, p.nombre", null);
    }

    public Producto buscarPorId(int idProducto) throws SQLException {
        validarId(idProducto);
        ArrayList<Producto> lista = consultar(CONSULTA + "WHERE p.id_producto = ?", idProducto);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private ArrayList<Producto> consultar(String sql, Integer id) throws SQLException {
        ArrayList<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(leerProducto(rs));
            }
        }
        return lista;
    }

    static Producto leerProducto(ResultSet rs) throws SQLException {
        Categoria cat = new Categoria(rs.getInt("id_categoria"), rs.getString("nombre_categoria"),
                rs.getString("descripcion"));
        Proveedor prov = new Proveedor(rs.getInt("id_proveedor"), rs.getString("nit"),
                rs.getString("razon_social"), rs.getString("telefono"), rs.getString("rubro"));
        return new Producto(rs.getInt("id_producto"), rs.getString("codigo"), rs.getString("nombre_producto"),
                rs.getInt("stock_actual"), rs.getInt("stock_minimo"), cat, prov);
    }

    // Métodos internos que reciben la misma conexión de la transacción de inventario.
    int consultarStockBloqueado(Connection con, int idProducto) throws SQLException {
        validarId(idProducto);
        String sql = "SELECT stock_actual FROM producto WHERE id_producto = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("No existe el producto indicado.");
                int stock = rs.getInt("stock_actual");
                if (stock < 0) throw new SQLException("El producto tiene un stock inválido en la base de datos.");
                return stock;
            }
        }
    }

    void actualizarStock(Connection con, int idProducto, int nuevoStock) throws SQLException {
        if (nuevoStock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        String sql = "UPDATE producto SET stock_actual = ? WHERE id_producto = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, idProducto);
            if (ps.executeUpdate() != 1) throw new SQLException("No se pudo actualizar el stock.");
        }
    }

    static int obtenerId(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (!rs.next()) throw new SQLException("No se obtuvo el ID del registro.");
            return rs.getInt(1);
        }
    }

    static void validarId(int idProducto) {
        if (idProducto <= 0) throw new IllegalArgumentException("Selecciona un producto registrado.");
    }

    private void validarRelaciones(Producto prod) {
        if (prod == null || prod.getCategoria().getIdCategoria() <= 0 || prod.getProveedor().getIdProveedor() <= 0) {
            throw new IllegalArgumentException("Selecciona una categoría y un proveedor registrados.");
        }
    }
}
