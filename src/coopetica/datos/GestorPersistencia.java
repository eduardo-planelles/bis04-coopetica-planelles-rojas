/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import java.io.File;
import java.io.IOException;

/**
 * Guarda la carpeta de datos y los nombres de los archivos de texto del
 * sistema; hay una sola instancia.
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

    /**
     * Crea el gestor con la carpeta "datos" por defecto.
     */
    private GestorPersistencia() {
        carpeta = new File("datos");
    }

    /**
     * Devuelve la unica instancia del gestor; la crea la primera vez.
     *
     * @return la instancia del gestor
     */
    public static GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Devuelve la carpeta donde se guardan los archivos de datos.
     *
     * @return la carpeta de datos
     */
    public File getCarpeta() {
        return carpeta;
    }

    /**
     * Cambia la carpeta donde se guardan los archivos de datos.
     *
     * @param carpeta la carpeta nueva; no puede ser null
     * @throws IllegalArgumentException si la carpeta es null
     */
    public void setCarpeta(File carpeta) {
        if (carpeta == null) {
            throw new IllegalArgumentException("La carpeta de datos es obligatoria.");
        }
        this.carpeta = carpeta;
    }

    /**
     * Arma la ruta de un archivo dentro de la carpeta de datos.
     *
     * @param nombreArchivo nombre del archivo, por ejemplo CUENTAS
     * @return la ruta del archivo dentro de la carpeta
     */
    public String getRuta(String nombreArchivo) {
        return new File(carpeta, nombreArchivo).getPath();
    }

    /**
     * Crea la carpeta y el archivo si todavia no existen.
     *
     * @param ruta ruta del archivo
     * @return el archivo listo para leer o escribir
     * @throws IOException si no se puede crear la carpeta o el archivo
     */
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

    /**
     * Crea los seis archivos de datos que falten en la carpeta.
     *
     * @throws IOException si no se puede crear alguno de los archivos
     */
    public void prepararArchivos() throws IOException {
        String[] archivos = {SUCURSALES, ASOCIADOS, CUENTAS, PRESTAMOS, CUOTAS, PARAMETROS};
        for (String nombre : archivos) {
            prepararArchivo(getRuta(nombre));
        }
    }
}
