/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.time.LocalDate;

/**
 * Cuota mensual de un prestamo, con su monto, fecha de vencimiento y estado.
 *
 * @author Eduardo Planelles
 */
public class Cuota {

    private final int numero;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private EstadoCuota estado;

    /**
     * Crea una cuota en estado PENDIENTE.
     *
     * @param numero numero de la cuota dentro del prestamo
     * @param monto monto a pagar
     * @param fechaVencimiento fecha en que vence la cuota
     */
    Cuota(int numero, double monto, LocalDate fechaVencimiento) {
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = EstadoCuota.PENDIENTE;
    }

    /**
     * Devuelve el numero de la cuota.
     *
     * @return el numero
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Devuelve el monto de la cuota.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve la fecha de vencimiento de la cuota.
     *
     * @return la fecha de vencimiento
     */
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /**
     * Devuelve el estado de la cuota.
     *
     * @return PENDIENTE, PAGADA o ANULADA
     */
    public EstadoCuota getEstado() {
        return estado;
    }

    /**
     * Cambia el estado de la cuota a PAGADA.
     */
    void marcarPagada() {
        estado = EstadoCuota.PAGADA;
    }

    /**
     * Cambia el estado de la cuota a ANULADA.
     */
    void anular() {
        estado = EstadoCuota.ANULADA;
    }

    /**
     * Vuelve a poner la cuota en PENDIENTE; se usa al activar un prestamo
     * anulado.
     */
    void reactivar() {
        estado = EstadoCuota.PENDIENTE;
    }

    /**
     * Devuelve los datos de la cuota en una linea.
     *
     * @return numero, monto, fecha de vencimiento y estado
     */
    @Override
    public String toString() {
        return "Cuota " + numero + " - " + monto + " - vence " + fechaVencimiento + " - " + estado;
    }
}
