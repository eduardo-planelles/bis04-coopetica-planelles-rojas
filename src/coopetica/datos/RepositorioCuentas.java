/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author Eduardo Planelles
 */
public interface RepositorioCuentas {

    ArrayList<Cuenta> listar() throws IOException;

    void guardarTodas(ArrayList<Cuenta> cuentas) throws IOException;
}
