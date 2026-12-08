/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author Eduardo Planelles
 */
public class InteresCompuesto implements TasaInteres {

    public static final String CODIGO = "COMPUESTO";

    @Override
    public double calcularTotal(double monto, int plazoMeses, double tasaAnual) {
        double tasaMensual = tasaAnual / 12;
        return monto * Math.pow(1 + tasaMensual, plazoMeses);
    }

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String toString() {
        return "Interes compuesto";
    }
}
