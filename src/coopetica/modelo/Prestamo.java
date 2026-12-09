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
 * Prestamo de un asociado con su plan de cuotas mensuales.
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

    /**
     * Crea un prestamo activo con interes simple y genera sus cuotas.
     *
     * @param numero numero del prestamo, sin comas
     * @param cedulaAsociado cedula del asociado, sin comas
     * @param monto monto prestado, mayor que cero
     * @param plazoMeses plazo en meses, mayor que cero
     * @param tasaAnual tasa de interes anual, no negativa
     * @param fechaSolicitud fecha en que se pidio el prestamo
     * @throws IllegalArgumentException si algun dato es invalido
     */
    public Prestamo(String numero, String cedulaAsociado, double monto, int plazoMeses, double tasaAnual, LocalDate fechaSolicitud) {
        this(numero, cedulaAsociado, monto, plazoMeses, tasaAnual, new InteresSimple(), fechaSolicitud);
    }

    /**
     * Crea un prestamo activo con el tipo de interes indicado y genera una
     * cuota por cada mes del plazo. El numero y la cedula quedan en mayuscula,
     * asi A100 y a100 son el mismo asociado.
     *
     * @param numero numero del prestamo, sin comas
     * @param cedulaAsociado cedula del asociado, sin comas
     * @param monto monto prestado, mayor que cero
     * @param plazoMeses plazo en meses, mayor que cero
     * @param tasaAnual tasa de interes anual, no negativa
     * @param tipoInteres interes simple o compuesto
     * @param fechaSolicitud fecha en que se pidio el prestamo
     * @throws IllegalArgumentException si falta un dato, lleva comas o el
     * monto, el plazo o la tasa no son validos
     */
    public Prestamo(String numero, String cedulaAsociado, double monto, int plazoMeses, double tasaAnual,
            TasaInteres tipoInteres, LocalDate fechaSolicitud) {
        if (numero == null || numero.isBlank() || numero.contains(",")
                || cedulaAsociado == null || cedulaAsociado.isBlank() || cedulaAsociado.contains(",")
                || !Double.isFinite(monto) || monto <= 0 || plazoMeses <= 0
                || !Double.isFinite(tasaAnual) || tasaAnual < 0
                || tipoInteres == null || fechaSolicitud == null) {
            throw new IllegalArgumentException("Datos de prestamo invalidos.");
        }
        this.numero = numero.trim().toUpperCase();
        this.cedulaAsociado = cedulaAsociado.trim().toUpperCase();
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.tipoInteres = tipoInteres;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = EstadoPrestamo.ACTIVO;
        generarCuotas();
    }

    /**
     * Crea una cuota por mes del plazo, todas del mismo monto; cada una vence
     * un mes despues de la anterior, contando desde la fecha de solicitud.
     */
    private void generarCuotas() {
        double montoCuota = calcularMontoCuota();
        for (int i = 1; i <= plazoMeses; i++) {
            cuotas.add(new Cuota(i, montoCuota, fechaSolicitud.plusMonths(i)));
        }
    }

    /**
     * Calcula el monto de cada cuota: el total a pagar entre el plazo,
     * redondeado a dos decimales.
     *
     * @return el monto de una cuota
     */
    public double calcularMontoCuota() {
        double total = tipoInteres.calcularTotal(monto, plazoMeses, tasaAnual);
        return Math.round(total / plazoMeses * 100) / 100.0;
    }

    /**
     * Devuelve el tipo de interes del prestamo.
     *
     * @return el tipo de interes
     */
    public TasaInteres getTipoInteres() {
        return tipoInteres;
    }

    /**
     * Devuelve el numero del prestamo.
     *
     * @return el numero
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Devuelve la cedula del asociado que pidio el prestamo.
     *
     * @return la cedula
     */
    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    /**
     * Devuelve el monto prestado.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve el plazo del prestamo en meses.
     *
     * @return el plazo en meses
     */
    public int getPlazoMeses() {
        return plazoMeses;
    }

    /**
     * Devuelve la tasa de interes anual.
     *
     * @return la tasa anual
     */
    public double getTasaAnual() {
        return tasaAnual;
    }

    /**
     * Devuelve la fecha en que se pidio el prestamo.
     *
     * @return la fecha de solicitud
     */
    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Devuelve el estado del prestamo.
     *
     * @return el estado
     */
    public EstadoPrestamo getEstado() {
        return estado;
    }

    /**
     * Indica si el prestamo esta activo.
     *
     * @return true si el estado es ACTIVO
     */
    public boolean estaActivo() {
        return estado == EstadoPrestamo.ACTIVO;
    }

    /**
     * Devuelve una copia de la lista de cuotas.
     *
     * @return las cuotas del prestamo
     */
    public ArrayList<Cuota> getCuotas() {
        return new ArrayList<>(cuotas);
    }

    /**
     * Busca una cuota por su numero.
     *
     * @param numeroCuota numero de la cuota
     * @return la cuota, o null si no existe
     */
    public Cuota getCuota(int numeroCuota) {
        for (Cuota c : cuotas) {
            if (c.getNumero() == numeroCuota) {
                return c;
            }
        }
        return null;
    }

    /**
     * Marca una cuota pendiente como pagada; si ya no quedan pendientes, el
     * prestamo pasa a PAGADO.
     *
     * @param numeroCuota numero de la cuota a pagar
     * @throws CoopeTicaException si el prestamo no esta activo, la cuota no
     * existe o no esta pendiente
     */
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

    /**
     * Anula el prestamo y sus cuotas pendientes; las pagadas no cambian.
     *
     * @throws CoopeTicaException si el prestamo no esta activo
     */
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

    /**
     * Vuelve a activar un prestamo anulado y reactiva sus cuotas anuladas. Si
     * no le queda ninguna cuota pendiente, queda como PAGADO.
     *
     * @throws CoopeTicaException si el prestamo no esta anulado
     */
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

    /**
     * Cuenta las cuotas que estan en el estado indicado.
     *
     * @param estadoCuota estado a contar
     * @return la cantidad de cuotas en ese estado
     */
    public int cantidadCuotas(EstadoCuota estadoCuota) {
        int cantidad = 0;
        for (Cuota c : cuotas) {
            if (c.getEstado() == estadoCuota) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Suma el monto de las cuotas pendientes.
     *
     * @return el saldo pendiente del prestamo
     */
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

    /**
     * Compara dos prestamos por su numero.
     *
     * @param otro objeto a comparar
     * @return true si tienen el mismo numero
     */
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

    /**
     * Calcula el hash con el numero, igual que equals.
     *
     * @return el hash del prestamo
     */
    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    /**
     * Devuelve los datos del prestamo en una linea: numero, asociado, monto,
     * plazo, tipo de interes, cuota y estado.
     *
     * @return el prestamo como texto
     */
    @Override
    public String toString() {
        return "Prestamo " + numero + " - asociado " + cedulaAsociado + " - monto " + monto
                + " - " + plazoMeses + " meses - " + tipoInteres + " - cuota " + calcularMontoCuota() + " - " + estado;
    }
}
