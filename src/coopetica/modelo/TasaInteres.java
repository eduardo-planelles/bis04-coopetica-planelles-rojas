/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coopetica.modelo;

/**
 * Forma de calcular el interes de un prestamo (simple o compuesto).
 *
 * @author Eduardo Planelles
 */
public interface TasaInteres {

    /**
     * Calcula el total a pagar: el monto mas los intereses del plazo.
     *
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa de interes anual
     * @return el total a pagar
     */
    double calcularTotal(double monto, int plazoMeses, double tasaAnual);

    /**
     * Devuelve el codigo del tipo de interes, el que se guarda en el archivo.
     *
     * @return el codigo del tipo de interes
     */
    String getCodigo();
}
