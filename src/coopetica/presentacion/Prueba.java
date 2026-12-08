/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.logica.AsociadoServicio;
import coopetica.modelo.Asociado;
import java.io.IOException;

/**
 *
 * @author Eduardo Planelles
 */
public class Prueba {

    public static void main(String[] args) {
        try {
            AsociadoServicio servicio = new AsociadoServicio(new AsociadoArchivoDAO());

            Asociado[] pruebas = {
                new Asociado("118450236", "Juana Pereira Gomez", 350000),
                new Asociado("206730415", "Jose Luis Perez", 128500),
                new Asociado("301220788", "Jaime Soto Vega", 75000),
                new Asociado("301220999", "Juan Carlos Herrera", 1750000),
                new Asociado("", "Sin Cedula", 1000)
            };

            System.out.println("-- Probar deposito de aportes --");
            Asociado pruebaDeposito = pruebas[0];
            pruebaDeposito.depositarAporte(50000);
            System.out.println("Deposito valido: " + pruebaDeposito + " se deposito (50000)");
            
            pruebaDeposito = pruebas[1];
            pruebaDeposito.depositarAporte(1000000);
            System.out.println("Deposito valido: " + pruebaDeposito + " se deposito (1000000)");

            try {
                pruebaDeposito.depositarAporte(-100);
                System.out.println("ERROR: se acepto un monto invalido");
            } catch (IllegalArgumentException e) {
                System.out.println("Deposito invalido rechazado: " + e.getMessage());
            }

            System.out.println();
            System.out.println("-- Registrar objetos de prueba --");
            for (Asociado a : pruebas) {
                try {
                    servicio.registrar(a);
                    System.out.println("Registrado: " + a);
                } catch (IllegalArgumentException e) {
                    System.out.println("No se registro " + a.getCedula() + ": " + e.getMessage());
                }
            }

            System.out.println();
            System.out.println("-- Asociados en el archivo --");
            for (Asociado a : servicio.listar()) {
                System.out.println(a);
            }
        } catch (IOException e) {
            System.out.println("Error con el archivo de asociados: " + e.getMessage());
        }
    }
}
