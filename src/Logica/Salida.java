package Logica;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import Datos.SalidaDAO;

public class Salida extends Movimiento {
    private int idSalida;
    private final String motivo;

    public Salida(Producto producto, int cantidad, String motivo) {
        this(LocalDateTime.now(), cantidad, producto, motivo);
    }

    public Salida(LocalDateTime fecha, int cantidad, Producto producto, String motivo) {
        super(fecha, cantidad, producto);
        this.motivo = motivo == null ? "" : motivo.trim();
        if (this.motivo.length() > 100) {
            throw new IllegalArgumentException("El motivo admite hasta 100 caracteres.");
        }
    }

    public Salida(int idSalida, LocalDateTime fecha, int cantidad, Producto producto, String motivo) {
        this(fecha, cantidad, producto, motivo);
        setIdSalida(idSalida);
    }

    public int getIdSalida() { return idSalida; }
    public void setIdSalida(int idSalida) {
        if (idSalida < 0) throw new IllegalArgumentException("ID de salida inválido.");
        this.idSalida = idSalida;
    }
    public String getMotivo() { return motivo; }

    @Override
    public void registrar() throws SQLException {
        new SalidaDAO().insertar(this);
    }

    @Override
    public String getTipo() { return "SALIDA"; }

    @Override
    public String mostrar() {
        return getTipo() + " | " + getFecha() + " | " + getProducto().getNombre()
                + " | Cantidad: " + getCantidad() + " | " + motivo;
    }

    public static ArrayList<Salida> listarTodas() throws SQLException {
        return new SalidaDAO().listar();
    }
}
