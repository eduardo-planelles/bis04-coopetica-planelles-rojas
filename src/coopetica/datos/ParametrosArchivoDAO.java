/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Parametro;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Lee y guarda los parametros del sistema en el archivo parametros.txt.
 *
 * @author Eduardo Planelles
 */
public class ParametrosArchivoDAO {

    public static final String SI = "SI";
    public static final String NO = "NO";

    private final String nombreArchivo;

    /**
     * Usa el archivo de parametros de la carpeta de datos.
     *
     * @throws IOException si no se puede crear el archivo
     */
    public ParametrosArchivoDAO() throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.PARAMETROS));
    }

    /**
     * Usa el archivo de parametros con ese nombre y lo crea si no existe.
     *
     * @param nombreArchivo ruta del archivo
     * @throws IOException si no se puede crear el archivo
     */
    public ParametrosArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        GestorPersistencia.getInstancia().prepararArchivo(nombreArchivo);
    }

    /**
     * Lee el archivo y arma un parametro por linea: tipo, valor y SI o NO
     * segun este activo.
     *
     * @return la lista de parametros
     * @throws IOException si no se puede leer el archivo o una linea es
     * invalida
     */
    public ArrayList<Parametro> listar() throws IOException {
        ArrayList<Parametro> lista = new ArrayList<>();
        try (BufferedReader bR = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = bR.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                String[] d = linea.split(",", -1);
                try {
                    if (d.length != 3) {
                        throw new IllegalArgumentException("Cantidad de campos");
                    }
                    boolean activo = true;
                    if (d[2].equalsIgnoreCase(NO)) {
                        activo = false;
                    } else {
                        if (!d[2].equalsIgnoreCase(SI)) {
                            throw new IllegalArgumentException("El campo activo debe ser SI o NO");
                        }
                    }
                    lista.add(new Parametro(d[0], Double.parseDouble(d[1]), activo));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(nombreArchivo).getName() + ".", e);
                }
            }
        }
        return lista;
    }

    /**
     * Reescribe el archivo con una linea por parametro.
     *
     * @param parametros la lista completa de parametros
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardarTodos(ArrayList<Parametro> parametros) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Parametro p : parametros) {
                String activo = NO;
                if (p.isActivo()) {
                    activo = SI;
                }
                bW.append(p.getTipo() + "," + p.getValor() + "," + activo);
                bW.newLine();
            }
        }
    }
}
