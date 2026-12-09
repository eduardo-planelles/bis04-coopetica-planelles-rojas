/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Sucursal;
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
public class SucursalArchivoDAO {

    public static final String SI = "SI";
    public static final String NO = "NO";

    private final String nombreArchivo;

    public SucursalArchivoDAO() throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.SUCURSALES));
    }

    public SucursalArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        GestorPersistencia.getInstancia().prepararArchivo(nombreArchivo);
    }

    public ArrayList<Sucursal> listar() throws IOException {
        ArrayList<Sucursal> lista = new ArrayList<>();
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
                    if (d.length != 2 && d.length != 3) {
                        throw new IllegalArgumentException("Cantidad de campos");
                    }
                    boolean activo = true;
                    if (d.length == 3) {
                        if (d[2].equalsIgnoreCase(NO)) {
                            activo = false;
                        } else {
                            if (!d[2].equalsIgnoreCase(SI)) {
                                throw new IllegalArgumentException("El campo activo debe ser SI o NO");
                            }
                        }
                    }
                    lista.add(new Sucursal(d[0], d[1], activo));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(nombreArchivo).getName() + ".", e);
                }
            }
        }
        return lista;
    }

    public void guardarTodas(ArrayList<Sucursal> sucursales) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Sucursal s : sucursales) {
                String activo = NO;
                if (s.isActivo()) {
                    activo = SI;
                }
                bW.append(s.getCodigo() + "," + s.getNombre() + "," + activo);
                bW.newLine();
            }
        }
    }
}
