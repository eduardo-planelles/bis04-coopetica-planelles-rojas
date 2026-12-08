/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 *
 * @author Eduardo Planelles
 */
public class CuentaArchivoDAO implements RepositorioCuentas {

    private final String nombreArchivo;

    public CuentaArchivoDAO() throws IOException {
        this("datos/cuentas.txt");
    }

    public CuentaArchivoDAO(Path ruta) throws IOException {
        this(ruta.toString());
    }

    public CuentaArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        File archivo = new File(nombreArchivo);
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        if (!archivo.exists()) {
            archivo.createNewFile();
        }
    }

    @Override
    public ArrayList<Cuenta> listar() throws IOException {
        ArrayList<Cuenta> lista = new ArrayList<>();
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
                    double saldo = Double.parseDouble(d[3]);
                    double extra = Double.parseDouble(d[4]);
                    Cuenta c;
                    if (d[0].equals("A")) {
                        c = new CuentaAhorro(d[1], d[2], saldo, extra);
                    } else {
                        if (d[0].equals("C")) {
                            c = new CuentaCorriente(d[1], d[2], saldo, extra);
                        } else {
                            throw new IllegalArgumentException("Marca desconocida");
                        }
                    }
                    if (lista.contains(c)) {
                        throw new IllegalArgumentException("Cuenta repetida");
                    }
                    lista.add(c);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(nombreArchivo).getName() + ". Revise una copia del archivo.", e);
                }
            }
        }
        return lista;
    }

    @Override
    public void guardarTodas(ArrayList<Cuenta> cuentas) throws IOException {
        ArrayList<String> lineas = new ArrayList<>();
        for (Cuenta c : cuentas) {
            String marca;
            String extra;

            if (c instanceof CuentaAhorro) {
                marca = "A";
                extra = "" + ((CuentaAhorro) c).getTasaInteres();
            } else {
                if (c instanceof CuentaCorriente) {
                    marca = "C";
                    extra = "" + ((CuentaCorriente) c).getLimiteSobregiro();
                } else {
                    throw new IOException("Tipo de cuenta no soportado por el archivo: " + c.getTipo());
                }
            }
            lineas.add(marca + "," + c.getNumero() + "," + c.getCedulaAsociado() + "," + c.getSaldo() + "," + extra);
        }
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (String linea : lineas) {
                bW.append(linea);
                bW.newLine();
            }
        }
    }
}
