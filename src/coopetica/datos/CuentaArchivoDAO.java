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
 * Lee y guarda las cuentas en el archivo cuentas.txt.
 *
 * @author Eduardo Planelles
 */
public class CuentaArchivoDAO implements RepositorioCuentas {

    private final String nombreArchivo;

    /**
     * Usa el archivo de cuentas de la carpeta de datos.
     *
     * @throws IOException si no se puede crear el archivo
     */
    public CuentaArchivoDAO() throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.CUENTAS));
    }

    /**
     * Usa el archivo de cuentas que esta en esa ruta.
     *
     * @param ruta ruta del archivo
     * @throws IOException si no se puede crear el archivo
     */
    public CuentaArchivoDAO(Path ruta) throws IOException {
        this(ruta.toString());
    }

    /**
     * Usa el archivo de cuentas con ese nombre y lo crea si no existe.
     *
     * @param nombreArchivo ruta del archivo
     * @throws IOException si no se puede crear el archivo
     */
    public CuentaArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        GestorPersistencia.getInstancia().prepararArchivo(nombreArchivo);
    }

    /**
     * Lee el archivo y arma una cuenta de ahorro ("A") o corriente ("C") por
     * linea. Una linea mal formada o una cuenta repetida detiene la lectura.
     *
     * @return la lista de cuentas
     * @throws IOException si no se puede leer el archivo o una linea es
     * invalida
     */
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

    /**
     * Reescribe el archivo con una linea por cuenta: marca, numero, cedula,
     * saldo y tasa o limite de sobregiro.
     *
     * @param cuentas la lista completa de cuentas
     * @throws IOException si no se puede escribir el archivo o el tipo de
     * cuenta no es soportado
     */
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
