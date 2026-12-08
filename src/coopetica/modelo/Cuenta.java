/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public abstract class Cuenta {

    private final String numero;
    private final String cedulaAsociado;
    private double saldo;

    protected Cuenta(String numero, String cedulaAsociado, double saldo) {
        if (numero == null || numero.isBlank() || numero.contains(",") || cedulaAsociado == null || cedulaAsociado.isBlank() || cedulaAsociado.contains(",") || !Double.isFinite(saldo)) {
            throw new IllegalArgumentException("Datos de cuenta invalidos.");
        }
        this.numero = numero.trim();
        this.cedulaAsociado = cedulaAsociado.trim();
        this.saldo = saldo;
    }

    public String getNumero() {
        return numero;
    }

    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    public double getSaldo() {
        return saldo;
    }

    protected void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    protected boolean montoValido(double monto) {
        return Double.isFinite(monto) && monto > 0;
    }

    public void depositar(double monto) {
        if (!montoValido(monto) || !Double.isFinite(saldo + monto)) {
            throw new IllegalArgumentException("Monto invalido.");
        }
        saldo = saldo + monto;
    }

    public abstract boolean retirar(double monto);

    public abstract String getTipo();

    @Override
    public final boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cuenta)) {
            return false;
        }
        Cuenta c = (Cuenta) otro;
        return this.numero.equals(c.numero);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return getTipo() + " " + numero + " - asociado " + cedulaAsociado + " - saldo " + saldo;
    }
}
