/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.SaldoInsuficienteException;
import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public class Asociado {

    private final String cedula;
    private final String numeroAsociado;
    private String nombre;
    private Sucursal sucursal;
    private double saldoAportes;

    public Asociado(String cedula, String numeroAsociado, String nombre, Sucursal sucursal, double saldoAportes) {
        if (sucursal == null) {
            throw new IllegalArgumentException("El asociado debe pertenecer a una sucursal.");
        }
        this.cedula = cedula;
        this.numeroAsociado = numeroAsociado;
        this.nombre = nombre;
        this.sucursal = sucursal;
        this.saldoAportes = saldoAportes;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    public String getNombre() {
        return nombre;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public double getSaldoAportes() {
        return saldoAportes;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException("El asociado debe pertenecer a una sucursal.");
        }
        this.sucursal = sucursal;
    }

    public void depositarAporte(double monto) throws MontoInvalidoException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor a cero");
        }
        if (!Double.isFinite(saldoAportes + monto)) {
            throw new MontoInvalidoException("El saldo de aportes excede el valor permitido");
        }
        saldoAportes += monto;
    }

    public void retirarAporte(double monto) throws MontoInvalidoException, SaldoInsuficienteException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor a cero");
        }
        if (monto > saldoAportes) {
            throw new SaldoInsuficienteException("El retiro supera el saldo de aportes de " + cedula + " (" + saldoAportes + ")");
        }
        saldoAportes -= monto;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Asociado)) {
            return false;
        }
        Asociado a = (Asociado) otro;
        return Objects.equals(cedula, a.cedula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    @Override
    public String toString() {
        return "Asociado{" + "cedula=" + cedula + ", numero=" + numeroAsociado + ", nombre=" + nombre
                + ", sucursal=" + sucursal.getCodigo() + ", saldoAportes=" + saldoAportes + '}';
    }
}
