package Logica;

import java.sql.SQLException;
import java.time.LocalDateTime;

// Abstracción de los atributos y operaciones comunes a una entrada y una salida.
public abstract class Movimiento {
    private final LocalDateTime fecha;
    private final int cantidad;
    private final Producto producto;

    protected Movimiento(LocalDateTime fecha, int cantidad, Producto producto) {
        if (fecha == null) throw new IllegalArgumentException("La fecha es obligatoria.");
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva.");
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio.");
        this.fecha = fecha.withNano(0);
        this.cantidad = cantidad;
        this.producto = producto;
    }

    public LocalDateTime getFecha() { return fecha; }
    public int getCantidad() { return cantidad; }
    public Producto getProducto() { return producto; }

    public abstract void registrar() throws SQLException;
    public abstract String getTipo();
    public abstract String mostrar();
}
