/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.datos.GestorPersistencia;
import coopetica.datos.PrestamoArchivoDAO;
import coopetica.datos.SucursalArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.PrestamoActivoException;
import coopetica.logica.AsociadoServicio;
import coopetica.logica.PrestamoServicio;
import coopetica.logica.SucursalServicio;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import java.io.IOException;

/**
 * Prueba por consola de sucursales, asociados, aportes y prestamos, sin la
 * ventana.
 *
 * @author Eduardo Planelles
 */
public class Prueba {

    /**
     * Registra datos de ejemplo en los archivos y muestra en consola que las
     * reglas rechazan los casos invalidos.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        try {
            GestorPersistencia.getInstancia().prepararArchivos();

            SucursalServicio sucursales = new SucursalServicio(new SucursalArchivoDAO());
            AsociadoServicio servicio = new AsociadoServicio(new AsociadoArchivoDAO(new SucursalArchivoDAO()), sucursales);
            PrestamoServicio prestamos = new PrestamoServicio(new PrestamoArchivoDAO(), servicio);

            System.out.println("-- Sucursales --");
            Sucursal[] nuevas = {
                new Sucursal("S01", "San Jose Central"),
                new Sucursal("S02", "Heredia"),
                new Sucursal("S03", "Cartago")
            };
            for (Sucursal s : nuevas) {
                try {
                    sucursales.registrar(s);
                    System.out.println("Registrada: " + s);
                } catch (IllegalArgumentException e) {
                    System.out.println("No se registro " + s.getCodigo() + ": " + e.getMessage());
                }
            }

            Sucursal central = sucursales.buscar("S01");
            Sucursal heredia = sucursales.buscar("S02");
            Asociado[] pruebas = {
                new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000),
                new Asociado("206730415", "1002", "Jose Luis Perez", heredia, 128500),
                new Asociado("301220788", "1003", "Jaime Soto Vega", central, 75000),
                new Asociado("301220999", "1004", "Juan Carlos Herrera", heredia, 1750000),
                new Asociado("", "1005", "Sin Cedula", central, 1000)
            };

            System.out.println();
            System.out.println("-- Registrar asociados --");
            for (Asociado a : pruebas) {
                try {
                    servicio.registrar(a);
                    System.out.println("Registrado: " + a);
                } catch (IllegalArgumentException e) {
                    System.out.println("No se registro " + a.getCedula() + ": " + e.getMessage());
                }
            }

            System.out.println();
            System.out.println("-- Aportes --");
            servicio.depositarAporte("118450236", 50000);
            System.out.println("Deposito valido: " + servicio.buscarPorCedula("118450236"));
            try {
                servicio.depositarAporte("118450236", -100);
                System.out.println("ERROR: se acepto un monto invalido");
            } catch (MontoInvalidoException e) {
                System.out.println("Deposito invalido rechazado: " + e.getMessage());
            }
            try {
                servicio.retirarAporte("301220788", 999999);
                System.out.println("ERROR: se acepto un retiro mayor al saldo");
            } catch (CoopeTicaException e) {
                System.out.println("Retiro rechazado: " + e.getMessage());
            }

            System.out.println();
            System.out.println("-- Asociados de la sucursal S01 --");
            for (Asociado a : servicio.listarPorSucursal("S01")) {
                System.out.println(a);
            }

            System.out.println();
            System.out.println("-- Prestamos --");
            Prestamo p = prestamos.buscarActivo("206730415");
            if (p == null) {
                p = prestamos.solicitar("206730415", 1200000, 12, 0.12);
                System.out.println("Solicitado: " + p);
            }
            try {
                prestamos.solicitar("206730415", 500000, 12, 0.12);
                System.out.println("ERROR: se aceptaron dos prestamos activos");
            } catch (PrestamoActivoException e) {
                System.out.println("Segundo prestamo rechazado: " + e.getMessage());
            }

            Cuota pendiente = null;
            for (Cuota c : prestamos.listarCuotas(p.getNumero())) {
                if (pendiente == null && c.getEstado() == EstadoCuota.PENDIENTE) {
                    pendiente = c;
                }
            }
            if (pendiente != null) {
                prestamos.pagarCuota(p.getNumero(), pendiente.getNumero());
                System.out.println("Pagada la cuota " + pendiente.getNumero() + " de " + p.getNumero());
            }
            System.out.println("Cuotas de " + p.getNumero() + ":");
            for (Cuota c : prestamos.listarCuotas(p.getNumero())) {
                System.out.println("  " + c);
            }
        } catch (IOException e) {
            System.out.println("Error con los archivos de datos: " + e.getMessage());
        } catch (CoopeTicaException e) {
            System.out.println("Operacion rechazada: " + e.getMessage());
        }
    }
}
