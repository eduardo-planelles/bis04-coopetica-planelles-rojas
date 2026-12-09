/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.PrestamoArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.PrestamoActivoException;
import coopetica.modelo.Cuota;
import coopetica.modelo.InteresSimple;
import coopetica.modelo.Prestamo;
import coopetica.modelo.TasaInteres;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Eduardo Planelles
 */
public class PrestamoServicio {

    public static final int[] PLAZOS = {12, 36, 60};

    private final PrestamoArchivoDAO dao;
    private final AsociadoServicio asociados;

    public PrestamoServicio(PrestamoArchivoDAO dao, AsociadoServicio asociados) {
        this.dao = dao;
        this.asociados = asociados;
    }

    public ArrayList<Prestamo> listar() throws IOException {
        return dao.listar();
    }

    public ArrayList<Prestamo> listarActivos() throws IOException {
        ArrayList<Prestamo> activos = new ArrayList<>();
        for (Prestamo p : dao.listar()) {
            if (p.estaActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    public ArrayList<Prestamo> listarPorAsociado(String cedula) throws IOException {
        ArrayList<Prestamo> propios = new ArrayList<>();
        for (Prestamo p : dao.listar()) {
            if (p.getCedulaAsociado().equals(cedula)) {
                propios.add(p);
            }
        }
        return propios;
    }

    public Prestamo buscar(String numero) throws IOException {
        for (Prestamo p : dao.listar()) {
            if (p.getNumero().equals(numero)) {
                return p;
            }
        }
        return null;
    }

    public Prestamo buscarActivo(String cedula) throws IOException {
        for (Prestamo p : dao.listar()) {
            if (p.getCedulaAsociado().equals(cedula) && p.estaActivo()) {
                return p;
            }
        }
        return null;
    }

    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, new InteresSimple(), LocalDate.now());
    }

    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual, TasaInteres tipoInteres) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, tipoInteres, LocalDate.now());
    }

    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual, LocalDate fecha) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, new InteresSimple(), fecha);
    }

    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual,
            TasaInteres tipoInteres, LocalDate fecha) throws IOException, CoopeTicaException {
        if (tipoInteres == null) {
            throw new CoopeTicaException("Debe elegir el tipo de interes");
        }
        if (cedula == null || !asociados.existe(cedula)) {
            throw new CoopeTicaException("No existe un asociado con la cedula " + cedula);
        }
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto del prestamo debe ser mayor a cero");
        }
        if (!esPlazoValido(plazoMeses)) {
            throw new CoopeTicaException("El plazo debe ser de 12, 36 o 60 meses");
        }
        if (!Double.isFinite(tasaAnual) || tasaAnual < 0) {
            throw new CoopeTicaException("La tasa de interes no puede ser negativa");
        }
        Prestamo activo = buscarActivo(cedula);
        if (activo != null) {
            throw new PrestamoActivoException("El asociado " + cedula + " ya tiene el prestamo activo " + activo.getNumero());
        }
        ArrayList<Prestamo> prestamos = dao.listar();
        String numero = String.format("P-%04d", prestamos.size() + 1);
        Prestamo nuevo = new Prestamo(numero, cedula, monto, plazoMeses, tasaAnual, tipoInteres, fecha);
        prestamos.add(nuevo);
        dao.guardarTodos(prestamos);
        return nuevo;
    }

    public boolean esPlazoValido(int plazoMeses) {
        for (int plazo : PLAZOS) {
            if (plazo == plazoMeses) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Cuota> listarCuotas(String numeroPrestamo) throws IOException, CoopeTicaException {
        return buscarEn(dao.listar(), numeroPrestamo).getCuotas();
    }

    public void pagarCuota(String numeroPrestamo, int numeroCuota) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        buscarEn(prestamos, numeroPrestamo).pagarCuota(numeroCuota);
        dao.guardarTodos(prestamos);
    }

    public void anular(String numeroPrestamo) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        buscarEn(prestamos, numeroPrestamo).anular();
        dao.guardarTodos(prestamos);
    }

    public void activar(String numeroPrestamo) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        Prestamo prestamo = buscarEn(prestamos, numeroPrestamo);
        for (Prestamo p : prestamos) {
            if (p.estaActivo() && p.getCedulaAsociado().equals(prestamo.getCedulaAsociado())) {
                throw new PrestamoActivoException("El asociado " + p.getCedulaAsociado() + " ya tiene el prestamo activo "
                        + p.getNumero() + "; no se puede activar " + numeroPrestamo + ".");
            }
        }
        prestamo.activar();
        dao.guardarTodos(prestamos);
    }

    private Prestamo buscarEn(ArrayList<Prestamo> prestamos, String numero) throws CoopeTicaException {
        for (Prestamo p : prestamos) {
            if (p.getNumero().equals(numero)) {
                return p;
            }
        }
        throw new CoopeTicaException("No existe el prestamo " + numero);
    }
}
