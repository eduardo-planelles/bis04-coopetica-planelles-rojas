/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 * Se lanza cuando un retiro supera el saldo de aportes del asociado.
 *
 * @author Eduardo Planelles
 */
public class SaldoInsuficienteException extends CoopeTicaException {

    /**
     * Crea la excepcion con el mensaje que se le muestra al usuario.
     *
     * @param mensaje el mensaje del error
     */
    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
