/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author Eduardo Planelles
 */
public class InteresSimple implements TasaInteres {

    public static final String CODIGO = "SIMPLE";

    @Override
    public double calcularTotal(double monto, int plazoMeses, double tasaAnual) {
        return monto + monto * tasaAnual * plazoMeses / 12;
    }

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String toString() {
        return "Interes simple";
    }
}
