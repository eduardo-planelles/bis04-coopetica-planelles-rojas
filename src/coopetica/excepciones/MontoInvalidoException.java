/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 * Se lanza cuando un monto no es mayor a cero o pasa del valor permitido.
 *
 * @author Eduardo Planelles
 */
public class MontoInvalidoException extends CoopeTicaException {

    /**
     * Crea la excepcion con el mensaje que se le muestra al usuario.
     *
     * @param mensaje el mensaje del error
     */
    public MontoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
