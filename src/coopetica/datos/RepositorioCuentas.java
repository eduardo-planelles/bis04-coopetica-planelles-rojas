/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Define como se leen y se guardan las cuentas, en archivo o en memoria.
 *
 * @author Eduardo Planelles
 */
public interface RepositorioCuentas {

    /**
     * Devuelve todas las cuentas guardadas.
     *
     * @return la lista de cuentas
     * @throws IOException si no se pueden leer las cuentas
     */
    ArrayList<Cuenta> listar() throws IOException;

    /**
     * Reemplaza las cuentas guardadas por las de la lista.
     *
     * @param cuentas la lista completa de cuentas
     * @throws IOException si no se pueden guardar las cuentas
     */
    void guardarTodas(ArrayList<Cuenta> cuentas) throws IOException;
}
