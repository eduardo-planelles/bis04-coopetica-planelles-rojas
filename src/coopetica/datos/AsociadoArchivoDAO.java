/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Eduardo Planelles
 */
public class AsociadoArchivoDAO {

    private final String nombreArchivo;
    private final SucursalArchivoDAO sucursales;

    public AsociadoArchivoDAO(SucursalArchivoDAO sucursales) throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.ASOCIADOS), sucursales);
    }

    public AsociadoArchivoDAO(String nombreArchivo, SucursalArchivoDAO sucursales) throws IOException {
        this.nombreArchivo = nombreArchivo;
        this.sucursales = sucursales;
        GestorPersistencia.getInstancia().prepararArchivo(nombreArchivo);
    }

    public List<Asociado> listar() throws IOException {
        ArrayList<Sucursal> listaSucursales = sucursales.listar();
        List<Asociado> lista = new ArrayList<>();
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
                    if (d.length != 5) {
                        throw new IllegalArgumentException("Cantidad de campos");
                    }
                    Sucursal sucursal = buscarSucursal(listaSucursales, d[3]);
                    if (sucursal == null) {
                        throw new IllegalArgumentException("Sucursal " + d[3] + " no existe");
                    }
                    lista.add(new Asociado(d[0], d[1], d[2], sucursal, Double.parseDouble(d[4])));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(nombreArchivo).getName() + ": " + e.getMessage(), e);
                }
            }
        }
        return lista;
    }

    private Sucursal buscarSucursal(ArrayList<Sucursal> lista, String codigo) {
        for (Sucursal s : lista) {
            if (s.getCodigo().equals(codigo)) {
                return s;
            }
        }
        return null;
    }

    public void agregar(Asociado a) throws IOException {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(nombreArchivo, true))) {
            bufferedWriter.append(linea(a));
            bufferedWriter.newLine();
        }
    }

    public void guardarTodos(List<Asociado> asociados) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (Asociado a : asociados) {
                bW.append(linea(a));
                bW.newLine();
            }
        }
    }

    private String linea(Asociado a) {
        return a.getCedula() + "," + a.getNumeroAsociado() + "," + a.getNombre() + ","
                + a.getSucursal().getCodigo() + "," + a.getSaldoAportes();
    }
}
