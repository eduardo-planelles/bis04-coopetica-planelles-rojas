/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import coopetica.excepciones.CoopeTicaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public class Prestamo {

    private final String numero;
    private final String cedulaAsociado;
    private final double monto;
    private final int plazoMeses;
    private final double tasaAnual;
    private final LocalDate fechaSolicitud;
    private final TasaInteres tipoInteres;
    private EstadoPrestamo estado;
    private final ArrayList<Cuota> cuotas = new ArrayList<>();

    public Prestamo(String numero, String cedulaAsociado, double monto, int plazoMeses, double tasaAnual, LocalDate fechaSolicitud) {
        this(numero, cedulaAsociado, monto, plazoMeses, tasaAnual, new InteresSimple(), fechaSolicitud);
    }

    public Prestamo(String numero, String cedulaAsociado, double monto, int plazoMeses, double tasaAnual,
            TasaInteres tipoInteres, LocalDate fechaSolicitud) {
        if (numero == null || numero.isBlank() || numero.contains(",")
                || cedulaAsociado == null || cedulaAsociado.isBlank() || cedulaAsociado.contains(",")
                || !Double.isFinite(monto) || monto <= 0 || plazoMeses <= 0
                || !Double.isFinite(tasaAnual) || tasaAnual < 0
                || tipoInteres == null || fechaSolicitud == null) {
            throw new IllegalArgumentException("Datos de prestamo invalidos.");
        }
        this.numero = numero.trim();
        this.cedulaAsociado = cedulaAsociado.trim();
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.tipoInteres = tipoInteres;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = EstadoPrestamo.ACTIVO;
        generarCuotas();
    }

    private void generarCuotas() {
        double montoCuota = calcularMontoCuota();
        for (int i = 1; i <= plazoMeses; i++) {
            cuotas.add(new Cuota(i, montoCuota, fechaSolicitud.plusMonths(i)));
        }
    }

    public double calcularMontoCuota() {
        double total = tipoInteres.calcularTotal(monto, plazoMeses, tasaAnual);
        return Math.round(total / plazoMeses * 100) / 100.0;
    }

    public TasaInteres getTipoInteres() {
        return tipoInteres;
    }

    public String getNumero() {
        return numero;
    }

    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    public double getMonto() {
        return monto;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public double getTasaAnual() {
        return tasaAnual;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public boolean estaActivo() {
        return estado == EstadoPrestamo.ACTIVO;
    }

    public ArrayList<Cuota> getCuotas() {
        return new ArrayList<>(cuotas);
    }

    public Cuota getCuota(int numeroCuota) {
        for (Cuota c : cuotas) {
            if (c.getNumero() == numeroCuota) {
                return c;
            }
        }
        return null;
    }

    public void pagarCuota(int numeroCuota) throws CoopeTicaException {
        if (!estaActivo()) {
            throw new CoopeTicaException("El prestamo " + numero + " no esta activo (" + estado + ").");
        }
        Cuota cuota = getCuota(numeroCuota);
        if (cuota == null) {
            throw new CoopeTicaException("El prestamo " + numero + " no tiene la cuota " + numeroCuota + ".");
        }
        if (cuota.getEstado() != EstadoCuota.PENDIENTE) {
            throw new CoopeTicaException("La cuota " + numeroCuota + " del prestamo " + numero + " ya esta " + cuota.getEstado() + ".");
        }
        cuota.marcarPagada();
        if (cantidadCuotas(EstadoCuota.PENDIENTE) == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    public void anular() throws CoopeTicaException {
        if (!estaActivo()) {
            throw new CoopeTicaException("Solo se puede anular un prestamo activo; " + numero + " esta " + estado + ".");
        }
        Iterator<Cuota> it = cuotas.iterator();
        while (it.hasNext()) {
            Cuota c = it.next();
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                c.anular();
            }
        }
        estado = EstadoPrestamo.ANULADO;
    }

    public void activar() throws CoopeTicaException {
        if (estado != EstadoPrestamo.ANULADO) {
            throw new CoopeTicaException("Solo se puede activar un prestamo anulado; " + numero + " esta " + estado + ".");
        }
        for (Cuota c : cuotas) {
            if (c.getEstado() == EstadoCuota.ANULADA) {
                c.reactivar();
            }
        }
        estado = EstadoPrestamo.ACTIVO;
        if (cantidadCuotas(EstadoCuota.PENDIENTE) == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    public int cantidadCuotas(EstadoCuota estadoCuota) {
        int cantidad = 0;
        for (Cuota c : cuotas) {
            if (c.getEstado() == estadoCuota) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public double saldoPendiente() {
        double saldo = 0;
        Iterator<Cuota> it = cuotas.iterator();
        while (it.hasNext()) {
            Cuota c = it.next();
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                saldo = saldo + c.getMonto();
            }
        }
        return saldo;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Prestamo)) {
            return false;
        }
        Prestamo p = (Prestamo) otro;
        return numero.equals(p.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return "Prestamo " + numero + " - asociado " + cedulaAsociado + " - monto " + monto
                + " - " + plazoMeses + " meses - " + tipoInteres + " - cuota " + calcularMontoCuota() + " - " + estado;
    }
}
