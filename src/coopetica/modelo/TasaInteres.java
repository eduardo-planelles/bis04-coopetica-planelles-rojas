/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author Eduardo Planelles
 */
public interface TasaInteres {

    double calcularTotal(double monto, int plazoMeses, double tasaAnual);

    String getCodigo();
}
