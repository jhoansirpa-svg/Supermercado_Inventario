package Logica;

import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ManejadorArchivos {

    private static final DateTimeFormatter FORMATO_ARCHIVO =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");

    public static void exportarCSV(Reporte reporte, File archivo) throws IOException {
        if (reporte == null || archivo == null) {
            throw new IllegalArgumentException("El reporte y el archivo de destino son obligatorios.");
        }

        try (FileOutputStream fos = new FileOutputStream(archivo);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {

            bw.write('\uFEFF');

            bw.write(escaparCSV(reporte.getTitulo()));
            bw.newLine();
            bw.write("Fecha de generación;" + reporte.getFechaGeneracion().format(Reporte.FORMATO_FECHA_HORA));
            bw.newLine();
            bw.newLine();

            String[] columnas = reporte.getColumnas();
            for (int i = 0; i < columnas.length; i++) {
                bw.write(escaparCSV(columnas[i]));
                if (i < columnas.length - 1) {
                    bw.write(";");
                }
            }
            bw.newLine();

            for (String[] fila : reporte.getDatos()) {
                for (int i = 0; i < fila.length; i++) {
                    bw.write(escaparCSV(fila[i]));
                    if (i < fila.length - 1) {
                        bw.write(";");
                    }
                }
                bw.newLine();
            }

            bw.newLine();
            bw.write(escaparCSV(reporte.obtenerResumen()));
            bw.newLine();
        }
    }

    public static void exportarTXT(Reporte reporte, File archivo) throws IOException {
        if (reporte == null || archivo == null) {
            throw new IllegalArgumentException("El reporte y el archivo de destino son obligatorios.");
        }

        try (FileOutputStream fos = new FileOutputStream(archivo);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            bw.write(reporte.generarContenidoTexto());
        }
    }

    public static void exportarBIN(Reporte reporte, File archivo) throws IOException {
        if (reporte == null || archivo == null) {
            throw new IllegalArgumentException("El reporte y el archivo de destino son obligatorios.");
        }

        try (FileOutputStream fos = new FileOutputStream(archivo);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(reporte);
        }
    }

    public static Reporte leerBIN(File archivo) throws IOException, ClassNotFoundException {
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo de origen es obligatorio.");
        }

        try (FileInputStream fis = new FileInputStream(archivo);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Reporte) ois.readObject();
        }
    }

    public static File seleccionarYExportar(Component padre, Reporte reporte, String formato) throws IOException {
        String ext = formato.trim().toLowerCase();
        if (!ext.equals("csv") && !ext.equals("txt") && !ext.equals("bin")) {
            throw new IllegalArgumentException("Formato no soportado: " + formato);
        }

        String nombreBase = reporte.getTitulo()
                .replaceAll("[^a-zA-Z0-9áéíóúÁÉÍÓÚñÑ]+", "_")
                + "_" + reporte.getFechaGeneracion().format(FORMATO_ARCHIVO) + "." + ext;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte como " + ext.toUpperCase());
        chooser.setSelectedFile(new File(nombreBase));

        if (ext.equals("csv")) {
            chooser.setFileFilter(new FileNameExtensionFilter("Archivo CSV compatible con Excel (*.csv)", "csv"));
        } else if (ext.equals("txt")) {
            chooser.setFileFilter(new FileNameExtensionFilter("Archivo de texto (*.txt)", "txt"));
        } else {
            chooser.setFileFilter(new FileNameExtensionFilter("Archivo binario de datos (*.bin)", "bin"));
        }

        int opcion = chooser.showSaveDialog(padre);
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File destino = chooser.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith("." + ext)) {
            destino = new File(destino.getAbsolutePath() + "." + ext);
        }

        if (ext.equals("csv")) {
            exportarCSV(reporte, destino);
        } else if (ext.equals("txt")) {
            exportarTXT(reporte, destino);
        } else {
            exportarBIN(reporte, destino);
        }
        return destino;
    }

    private static String escaparCSV(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace("\"", "\"\"");
        if (limpio.contains(";") || limpio.contains(",") || limpio.contains("\n") || limpio.contains("\"")) {
            return "\"" + limpio + "\"";
        }
        return limpio;
    }
}