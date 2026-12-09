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
 *
 * @author Eduardo Planelles
 */
public class ParametrosArchivoDAO {

    public static final String SI = "SI";
    public static final String NO = "NO";

    private final String nombreArchivo;

    public ParametrosArchivoDAO() throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.PARAMETROS));
    }

    public ParametrosArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        GestorPersistencia.getInstancia().prepararArchivo(nombreArchivo);
    }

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
