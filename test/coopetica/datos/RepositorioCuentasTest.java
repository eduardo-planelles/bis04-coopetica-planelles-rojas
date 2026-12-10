/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 * Prueba la interfaz con sus dos implementaciones: las dos deben comportarse
 * igual.
 *
 * @author Eduardo Planelles
 */
public class RepositorioCuentasTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private RepositorioCuentas[] repositorios;

    public RepositorioCuentasTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        File archivo = new File(carpeta.getRoot(), "cuentas.txt");
        repositorios = new RepositorioCuentas[]{
            new CuentaMemoriaDAO(),
            new CuentaArchivoDAO(archivo.getPath())
        };
    }

    @After
    public void tearDown() {
        repositorios = null;
    }

    private ArrayList<Cuenta> cuentasDePrueba() {
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        cuentas.add(new CuentaAhorro("A-001", "118450236", 120000.0, 0.05));
        cuentas.add(new CuentaCorriente("C-001", "206730415", 50000.0, 20000.0));
        cuentas.add(new CuentaAhorro("A-002", "301220788", 75000.0, 0.04));
        return cuentas;
    }

    /**
     * Test of listar method, of class RepositorioCuentas.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        for (RepositorioCuentas instance : repositorios) {
            ArrayList<Cuenta> result = instance.listar();
            assertEquals(instance.getClass().getSimpleName(), 0, result.size());
        }
    }

    /**
     * Test of guardarTodas method, of class RepositorioCuentas.
     */
    @Test
    public void testGuardarTodas() throws Exception {
        System.out.println("guardarTodas");
        for (RepositorioCuentas instance : repositorios) {
            String nombre = instance.getClass().getSimpleName();
            ArrayList<Cuenta> cuentas = cuentasDePrueba();
            instance.guardarTodas(cuentas);

            ArrayList<Cuenta> result = instance.listar();
            assertEquals(nombre, 3, result.size());
            assertEquals(nombre, cuentas, result);
            assertEquals(nombre, 75000.0, result.get(2).getSaldo(), 0.001);
        }
    }

    /**
     * Guardar otra vez reemplaza las cuentas anteriores.
     */
    @Test
    public void testGuardarTodasReemplaza() throws Exception {
        System.out.println("guardarTodas reemplaza");
        for (RepositorioCuentas instance : repositorios) {
            String nombre = instance.getClass().getSimpleName();
            instance.guardarTodas(cuentasDePrueba());

            ArrayList<Cuenta> cuentas = instance.listar();
            cuentas.get(0).depositar(5000.0);
            cuentas.remove(2);
            instance.guardarTodas(cuentas);

            ArrayList<Cuenta> result = instance.listar();
            assertEquals(nombre, 2, result.size());
            assertEquals(nombre, 125000.0, result.get(0).getSaldo(), 0.001);
        }
    }

}
