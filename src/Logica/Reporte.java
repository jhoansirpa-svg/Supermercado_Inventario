package Logica;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public abstract class Reporte implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String titulo;
    protected LocalDateTime fechaGeneracion;
    protected LocalDate fechaInicio;
    protected LocalDate fechaFin;
    protected String[] columnas;
    protected ArrayList<String[]> datos;

    protected static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Reporte(String titulo, String[] columnas) {
        this(titulo, columnas, null, null);
    }

    public Reporte(String titulo, String[] columnas, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha fin.");
        }
        this.titulo = titulo;
        this.columnas = columnas;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaGeneracion = LocalDateTime.now();
        this.datos = new ArrayList<>();
    }

    public abstract void generar() throws SQLException;

    public abstract String obtenerResumen();

    public String generarContenidoTexto() {
        StringBuilder sb = new StringBuilder();
        String separador = "================================================================================";

        sb.append(separador).append("\n");
        sb.append("SUPERMERCADO - ").append(titulo.toUpperCase()).append("\n");
        sb.append("Generado el: ").append(fechaGeneracion.format(FORMATO_FECHA_HORA)).append("\n");
        if (fechaInicio != null && fechaFin != null) {
            sb.append("Período: ").append(fechaInicio).append(" al ").append(fechaFin).append("\n");
        } else {
            sb.append("Período: Histórico completo\n");
        }
        sb.append(separador).append("\n\n");

        for (int i = 0; i < columnas.length; i++) {
            sb.append(String.format("%-20s", columnas[i]));
        }
        sb.append("\n");
        sb.append("--------------------------------------------------------------------------------\n");

        if (datos.isEmpty()) {
            sb.append("No se encontraron registros para los criterios seleccionados.\n");
        } else {
            for (String[] fila : datos) {
                for (String celda : fila) {
                    String valor = (celda != null) ? celda : "";
                    if (valor.length() > 18) {
                        valor = valor.substring(0, 17) + "…";
                    }
                    sb.append(String.format("%-20s", valor));
                }
                sb.append("\n");
            }
        }

        sb.append("\n--------------------------------------------------------------------------------\n");
        sb.append(obtenerResumen()).append("\n");
        sb.append(separador).append("\n");
        return sb.toString();
    }

    public String getTitulo() { return titulo; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String[] getColumnas() { return columnas; }
    public ArrayList<String[]> getDatos() { return datos; }
}