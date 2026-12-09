/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.SaldoInsuficienteException;
import java.util.Objects;

/**
 * Asociado de la cooperativa, con su sucursal y su saldo de aportes.
 *
 * @author Eduardo Planelles
 */
public class Asociado {

    private final String cedula;
    private final String numeroAsociado;
    private String nombre;
    private Sucursal sucursal;
    private double saldoAportes;

    /**
     * Crea un asociado; la sucursal es obligatoria.
     *
     * @param cedula cedula del asociado
     * @param numeroAsociado numero de asociado
     * @param nombre nombre completo
     * @param sucursal sucursal a la que pertenece
     * @param saldoAportes saldo inicial de aportes
     * @throws IllegalArgumentException si la sucursal es null
     */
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

    /**
     * Devuelve la cedula del asociado.
     *
     * @return la cedula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Devuelve el numero de asociado.
     *
     * @return el numero de asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Devuelve el nombre del asociado.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve la sucursal a la que pertenece el asociado.
     *
     * @return la sucursal
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Devuelve el saldo de aportes del asociado.
     *
     * @return el saldo de aportes
     */
    public double getSaldoAportes() {
        return saldoAportes;
    }

    /**
     * Cambia el nombre del asociado.
     *
     * @param nombre nombre nuevo
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Cambia la sucursal del asociado.
     *
     * @param sucursal sucursal nueva
     * @throws IllegalArgumentException si la sucursal es null
     */
    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException("El asociado debe pertenecer a una sucursal.");
        }
        this.sucursal = sucursal;
    }

    /**
     * Suma el monto al saldo de aportes.
     *
     * @param monto monto a depositar
     * @throws MontoInvalidoException si el monto es cero o negativo, o si el
     * saldo resultante es demasiado grande
     */
    public void depositarAporte(double monto) throws MontoInvalidoException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor a cero");
        }
        if (!Double.isFinite(saldoAportes + monto)) {
            throw new MontoInvalidoException("El saldo de aportes excede el valor permitido");
        }
        saldoAportes += monto;
    }

    /**
     * Resta el monto del saldo de aportes.
     *
     * @param monto monto a retirar
     * @throws MontoInvalidoException si el monto es cero o negativo
     * @throws SaldoInsuficienteException si el monto supera el saldo de aportes
     */
    public void retirarAporte(double monto) throws MontoInvalidoException, SaldoInsuficienteException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor a cero");
        }
        if (monto > saldoAportes) {
            throw new SaldoInsuficienteException("El retiro supera el saldo de aportes de " + cedula + " (" + saldoAportes + ")");
        }
        saldoAportes -= monto;
    }

    /**
     * Compara dos asociados por la cedula.
     *
     * @param otro objeto a comparar
     * @return true si es un asociado con la misma cedula
     */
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

    /**
     * Calcula el hash a partir de la cedula.
     *
     * @return el hash del asociado
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    /**
     * Devuelve los datos del asociado en una linea.
     *
     * @return cedula, numero, nombre, codigo de sucursal y saldo de aportes
     */
    @Override
    public String toString() {
        return "Asociado{" + "cedula=" + cedula + ", numero=" + numeroAsociado + ", nombre=" + nombre
                + ", sucursal=" + sucursal.getCodigo() + ", saldoAportes=" + saldoAportes + '}';
    }
}
