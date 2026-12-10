/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.InteresCompuesto;
import coopetica.modelo.InteresSimple;
import coopetica.modelo.Prestamo;
import coopetica.modelo.TasaInteres;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Lee y guarda los prestamos en prestamos.txt y sus cuotas en cuotas.txt.
 *
 * @author Eduardo Planelles
 */
public class PrestamoArchivoDAO {

    private final String archivoPrestamos;
    private final String archivoCuotas;

    /**
     * Usa los archivos de prestamos y de cuotas de la carpeta de datos.
     *
     * @throws IOException si no se pueden crear los archivos
     */
    public PrestamoArchivoDAO() throws IOException {
        this(GestorPersistencia.getInstancia().getRuta(GestorPersistencia.PRESTAMOS),
                GestorPersistencia.getInstancia().getRuta(GestorPersistencia.CUOTAS));
    }

    /**
     * Usa los archivos de prestamos y de cuotas con esos nombres y los crea si
     * no existen.
     *
     * @param archivoPrestamos ruta del archivo de prestamos
     * @param archivoCuotas ruta del archivo de cuotas
     * @throws IOException si no se pueden crear los archivos
     */
    public PrestamoArchivoDAO(String archivoPrestamos, String archivoCuotas) throws IOException {
        this.archivoPrestamos = archivoPrestamos;
        this.archivoCuotas = archivoCuotas;
        GestorPersistencia.getInstancia().prepararArchivo(archivoPrestamos);
        GestorPersistencia.getInstancia().prepararArchivo(archivoCuotas);
    }

    /**
     * Lee los prestamos, vuelve a marcar las cuotas pagadas y anula los que
     * estaban anulados. Si el estado guardado no coincide con el de las
     * cuotas, se detiene la lectura.
     *
     * @return la lista de prestamos con sus cuotas
     * @throws IOException si no se pueden leer los archivos o los datos no
     * cuadran
     */
    public ArrayList<Prestamo> listar() throws IOException {
        ArrayList<Prestamo> prestamos = new ArrayList<>();
        ArrayList<EstadoPrestamo> estados = new ArrayList<>();
        try (BufferedReader bR = new BufferedReader(new FileReader(archivoPrestamos))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = bR.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                String[] d = linea.split(",", -1);
                try {
                    if (d.length != 8) {
                        throw new IllegalArgumentException("Cantidad de campos");
                    }
                    Prestamo p = new Prestamo(d[0], d[1], Double.parseDouble(d[2]), Integer.parseInt(d[3]),
                            Double.parseDouble(d[4]), tipoInteres(d[7]), LocalDate.parse(d[5]));
                    if (prestamos.contains(p)) {
                        throw new IllegalArgumentException("Prestamo repetido");
                    }
                    prestamos.add(p);
                    estados.add(EstadoPrestamo.valueOf(d[6]));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(archivoPrestamos).getName() + ".", e);
                }
            }
        }
        marcarCuotasPagadas(prestamos);
        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo p = prestamos.get(i);
            try {
                if (estados.get(i) == EstadoPrestamo.ANULADO) {
                    p.anular();
                }
            } catch (CoopeTicaException e) {
                throw new IOException("El prestamo " + p.getNumero() + " no se puede anular: " + e.getMessage(), e);
            }
            if (p.getEstado() != estados.get(i)) {
                throw new IOException("El estado del prestamo " + p.getNumero() + " no coincide con sus cuotas.");
            }
        }
        return prestamos;
    }

    /**
     * Lee el archivo de cuotas y paga en cada prestamo las cuotas que estan
     * guardadas como PAGADA.
     *
     * @param prestamos los prestamos leidos del archivo
     * @throws IOException si no se puede leer el archivo o una linea es
     * invalida
     */
    private void marcarCuotasPagadas(ArrayList<Prestamo> prestamos) throws IOException {
        try (BufferedReader bR = new BufferedReader(new FileReader(archivoCuotas))) {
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
                    if (EstadoCuota.valueOf(d[4]) == EstadoCuota.PAGADA) {
                        Prestamo p = buscar(prestamos, d[0]);
                        if (p == null) {
                            throw new IllegalArgumentException("Prestamo " + d[0] + " no existe");
                        }
                        p.pagarCuota(Integer.parseInt(d[1]));
                    }
                } catch (IllegalArgumentException | CoopeTicaException e) {
                    throw new IOException("Linea " + numeroLinea + " invalida en " + new File(archivoCuotas).getName() + ": " + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Devuelve el calculo de interes que corresponde al codigo guardado.
     *
     * @param codigo codigo de InteresSimple o de InteresCompuesto
     * @return el interes simple o compuesto
     * @throws IllegalArgumentException si el codigo no es de
     * ninguno de los dos
     */
    private TasaInteres tipoInteres(String codigo) {
        if (codigo.equals(InteresSimple.CODIGO)) {
            return new InteresSimple();
        } else {
            if (codigo.equals(InteresCompuesto.CODIGO)) {
                return new InteresCompuesto();
            } else {
                throw new IllegalArgumentException("Tipo de interes desconocido: " + codigo);
            }
        }
    }

    /**
     * Busca en la lista el prestamo con ese numero.
     *
     * @param prestamos la lista de prestamos
     * @param numero numero del prestamo
     * @return el prestamo con ese numero, o null si no existe
     */
    private Prestamo buscar(ArrayList<Prestamo> prestamos, String numero) {
        for (Prestamo p : prestamos) {
            if (p.getNumero().equals(numero.trim().toUpperCase())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Reescribe los dos archivos: una linea por prestamo en prestamos.txt y
     * una linea por cuota en cuotas.txt.
     *
     * @param prestamos la lista completa de prestamos
     * @throws IOException si no se pueden escribir los archivos
     */
    public void guardarTodos(ArrayList<Prestamo> prestamos) throws IOException {
        try (BufferedWriter bP = new BufferedWriter(new FileWriter(archivoPrestamos)); BufferedWriter bC = new BufferedWriter(new FileWriter(archivoCuotas))) {
            for (Prestamo p : prestamos) {
                bP.append(p.getNumero() + "," + p.getCedulaAsociado() + "," + p.getMonto() + ","
                        + p.getPlazoMeses() + "," + p.getTasaAnual() + "," + p.getFechaSolicitud() + "," + p.getEstado()
                        + "," + p.getTipoInteres().getCodigo());
                bP.newLine();
                for (Cuota c : p.getCuotas()) {
                    bC.append(p.getNumero() + "," + c.getNumero() + "," + c.getMonto() + ","
                            + c.getFechaVencimiento() + "," + c.getEstado());
                    bC.newLine();
                }
            }
        }
    }
}
