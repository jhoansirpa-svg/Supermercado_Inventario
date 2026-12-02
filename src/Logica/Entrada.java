package Logica;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import Datos.EntradaDAO;

public class Entrada extends Movimiento {
    private int idEntrada;
    private final String observacion;
    private final Proveedor proveedor;

    public Entrada(Producto producto, int cantidad, String observacion) {
        this(LocalDateTime.now(), cantidad, producto,
                producto == null ? null : producto.getProveedor(), observacion);
    }

    public Entrada(LocalDateTime fecha, int cantidad, Producto producto,
                   Proveedor proveedor, String observacion) {
        super(fecha, cantidad, producto);
        if (proveedor == null) throw new IllegalArgumentException("El proveedor de la entrada es obligatorio.");
        this.proveedor = proveedor;
        this.observacion = observacion == null ? "" : observacion.trim();
        if (this.observacion.length() > 150) {
            throw new IllegalArgumentException("La observación admite hasta 150 caracteres.");
        }
    }

    public Entrada(int idEntrada, LocalDateTime fecha, int cantidad, Producto producto,
                   Proveedor proveedor, String observacion) {
        this(fecha, cantidad, producto, proveedor, observacion);
        setIdEntrada(idEntrada);
    }

    public int getIdEntrada() { return idEntrada; }
    public void setIdEntrada(int idEntrada) {
        if (idEntrada < 0) throw new IllegalArgumentException("ID de entrada inválido.");
        this.idEntrada = idEntrada;
    }
    public String getObservacion() { return observacion; }
    public Proveedor getProveedor() { return proveedor; }

    @Override
    public void registrar() throws SQLException {
        new EntradaDAO().insertar(this);
    }

    @Override
    public String getTipo() { return "ENTRADA"; }

    @Override
    public String mostrar() {
        return getTipo() + " | " + getFecha() + " | " + getProducto().getNombre()
                + " | Cantidad: " + getCantidad() + " | " + proveedor.getRazonSocial()
                + " | " + observacion;
    }

    public static ArrayList<Entrada> listarTodas() throws SQLException {
        return new EntradaDAO().listar();
    }
}
