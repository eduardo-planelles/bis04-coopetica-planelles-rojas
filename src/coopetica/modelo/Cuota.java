/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.time.LocalDate;

/**
 *
 * @author Eduardo Planelles
 */
public class Cuota {

    private final int numero;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private EstadoCuota estado;

    Cuota(int numero, double monto, LocalDate fechaVencimiento) {
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = EstadoCuota.PENDIENTE;
    }

    public int getNumero() {
        return numero;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public EstadoCuota getEstado() {
        return estado;
    }

    void marcarPagada() {
        estado = EstadoCuota.PAGADA;
    }

    void anular() {
        estado = EstadoCuota.ANULADA;
    }

    void reactivar() {
        estado = EstadoCuota.PENDIENTE;
    }

    @Override
    public String toString() {
        return "Cuota " + numero + " - " + monto + " - vence " + fechaVencimiento + " - " + estado;
    }
}
