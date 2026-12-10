/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package coopetica.presentacion;

/**
 * Panel que vuelve a cargar sus datos cuando se escoge su pestana en la
 * ventana principal.
 *
 * @author Eduardo Planelles
 */
public interface Refrescable {

    /**
     * Vuelve a leer los datos y los muestra en el panel.
     */
    void cargar();
}
