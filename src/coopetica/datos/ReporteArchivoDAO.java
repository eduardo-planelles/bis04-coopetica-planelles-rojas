/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Guarda el texto de un reporte en el archivo que elige la persona usuaria.
 *
 * @author Eduardo Planelles
 */
public class ReporteArchivoDAO {

    /**
     * Escribe el reporte linea por linea. Si la carpeta no existe, la crea.
     *
     * @param archivo archivo de destino; si ya existe se reemplaza
     * @param contenido texto del reporte
     * @throws IOException si no se puede crear la carpeta o escribir el archivo
     * @throws IllegalArgumentException si el archivo o el contenido
     * son null
     */
    public void guardar(File archivo, String contenido) throws IOException {
        if (archivo == null || contenido == null) {
            throw new IllegalArgumentException("El archivo y el contenido del reporte son obligatorios.");
        }
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getPath());
        }
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(archivo))) {
            for (String linea : contenido.split("\n", -1)) {
                bW.write(linea);
                bW.newLine();
            }
        }
    }
}
