/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import java.io.File;
import java.io.IOException;

/**
 *
 * @author Eduardo Planelles
 */
public class GestorPersistencia {

    public static final String SUCURSALES = "sucursales.txt";
    public static final String ASOCIADOS = "asociados.txt";
    public static final String CUENTAS = "cuentas.txt";
    public static final String PRESTAMOS = "prestamos.txt";
    public static final String CUOTAS = "cuotas.txt";
    public static final String PARAMETROS = "parametros.txt";

    private static GestorPersistencia instancia;

    private File carpeta;

    private GestorPersistencia() {
        carpeta = new File("datos");
    }

    public static GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    public File getCarpeta() {
        return carpeta;
    }

    public void setCarpeta(File carpeta) {
        if (carpeta == null) {
            throw new IllegalArgumentException("La carpeta de datos es obligatoria.");
        }
        this.carpeta = carpeta;
    }

    public String getRuta(String nombreArchivo) {
        return new File(carpeta, nombreArchivo).getPath();
    }

    public File prepararArchivo(String ruta) throws IOException {
        File archivo = new File(ruta);
        File padre = archivo.getAbsoluteFile().getParentFile();
        if (!padre.exists() && !padre.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + padre.getPath());
        }
        if (!archivo.exists()) {
            archivo.createNewFile();
        }
        return archivo;
    }

    public void prepararArchivos() throws IOException {
        String[] archivos = {SUCURSALES, ASOCIADOS, CUENTAS, PRESTAMOS, CUOTAS, PARAMETROS};
        for (String nombre : archivos) {
            prepararArchivo(getRuta(nombre));
        }
    }
}
