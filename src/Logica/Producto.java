package Logica;

import java.sql.SQLException;
import java.util.ArrayList;
import Datos.ProductoDAO;

public class Producto {
    private int idProducto;
    private String codigo;
    private String nombre;
    private int stockActual;
    private int stockMinimo;
    // Agregación: la categoría y el proveedor existen independientemente del producto.
    private Categoria categoria;
    private Proveedor proveedor;

    public Producto(String codigo, String nombre, int stockActual, int stockMinimo,
                    Categoria categoria, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setStockActual(stockActual);
        setStockMinimo(stockMinimo);
        setCategoria(categoria);
        setProveedor(proveedor);
    }

    public Producto(int idProducto, String codigo, String nombre, int stockActual,
                    int stockMinimo, Categoria categoria, Proveedor proveedor) {
        this(codigo, nombre, stockActual, stockMinimo, categoria, proveedor);
        setIdProducto(idProducto);
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) {
        if (idProducto < 0) throw new IllegalArgumentException("ID de producto inválido.");
        this.idProducto = idProducto;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty() || codigo.trim().length() > 20) {
            throw new IllegalArgumentException("El código debe tener entre 1 y 20 caracteres.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 100 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) {
        if (stockActual < 0) throw new IllegalArgumentException("El stock actual no puede ser negativo.");
        this.stockActual = stockActual;
    }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo < 0) throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        this.stockMinimo = stockMinimo;
    }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) {
        if (categoria == null) throw new IllegalArgumentException("La categoría es obligatoria.");
        this.categoria = categoria;
    }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) throw new IllegalArgumentException("El proveedor es obligatorio.");
        this.proveedor = proveedor;
    }

    // Estos dos métodos operan sobre el objeto en memoria, no sobre MySQL.
    public int aumentarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva.");
        if (cantidad > Integer.MAX_VALUE - stockActual) {
            throw new IllegalArgumentException("La cantidad supera el stock máximo representable.");
        }
        stockActual += cantidad;
        return stockActual;
    }

    public int descontarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva.");
        if (cantidad > stockActual) throw new IllegalArgumentException("Stock insuficiente.");
        stockActual -= cantidad;
        return stockActual;
    }

    public boolean requiereReposicion() {
        return stockActual <= stockMinimo;
    }

    public void registrar() throws SQLException {
        new ProductoDAO().insertar(this);
    }

    public void editar() throws SQLException {
        new ProductoDAO().actualizar(this);
    }

    public static ArrayList<Producto> listarTodos() throws SQLException {
        return new ProductoDAO().listar();
    }

    public static ArrayList<Producto> listarPorCategoria(int idCategoria) throws SQLException {
        return new ProductoDAO().listarPorCategoria(idCategoria);
    }

    public static ArrayList<Producto> listarParaReposicion() throws SQLException {
        return new ProductoDAO().listarParaReposicion();
    }

    public String mostrar() {
        return codigo + " | " + nombre + " | Categoría: " + categoria.getNombre()
                + " | Proveedor: " + proveedor.getRazonSocial() + " | Stock: " + stockActual
                + " | Mínimo: " + stockMinimo + (requiereReposicion() ? " | Reponer" : "");
    }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}
