/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 * Error de una regla del negocio de CoopeTica; las demas excepciones del
 * sistema heredan de esta.
 *
 * @author Eduardo Planelles
 */
public class CoopeTicaException extends Exception {

    /**
     * Crea la excepcion con el mensaje que se le muestra al usuario.
     *
     * @param mensaje el mensaje del error
     */
    public CoopeTicaException(String mensaje) {
        super(mensaje);
    }
}
