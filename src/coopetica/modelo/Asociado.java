/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author Eduardo Planelles
 */
public class Asociado {

    private String cedula;
    private String nombre;
    private double saldoAportes;

    public Asociado(String cedula, String nombre, double saldoAportes) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.saldoAportes = saldoAportes;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public double getSaldoAportes() {
        return saldoAportes;
    }

    public void setSaldoAportes(double saldoAportes) {
        this.saldoAportes = saldoAportes;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    @Override
    public String toString() {
        return "Asociado{" + "cedula=" + cedula + ", nombre=" + nombre + ", saldoAportes=" + saldoAportes + '}';
    }

    public void depositarAporte(double monto) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        if (!Double.isFinite(saldoAportes + monto)) {
            throw new IllegalArgumentException("El saldo de aportes excede el valor permitido");
        }
        saldoAportes += monto;
    }
}
