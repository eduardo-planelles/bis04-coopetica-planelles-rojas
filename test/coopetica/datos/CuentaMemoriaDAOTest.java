/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.util.ArrayList;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduardo Planelles
 */
public class CuentaMemoriaDAOTest {

    private CuentaMemoriaDAO instance;
    private ArrayList<Cuenta> cuentas;

    public CuentaMemoriaDAOTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new CuentaMemoriaDAO();
        cuentas = new ArrayList<>();
        cuentas.add(new CuentaAhorro("A-001", "118450236", 120000.0, 0.05));
        cuentas.add(new CuentaCorriente("C-001", "206730415", 50000.0, 20000.0));
    }

    @After
    public void tearDown() {
        instance = null;
        cuentas = null;
    }

    /**
     * Test of listar method, of class CuentaMemoriaDAO.
     */
    @Test
    public void testListar() {
        System.out.println("listar");
        ArrayList<Cuenta> result = instance.listar();
        assertEquals(0, result.size());

        instance.guardarTodas(cuentas);
        result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("A-001", result.get(0).getNumero());
        assertTrue(result.get(1) instanceof CuentaCorriente);
    }

    /**
     * listar entrega copias: cambiar una cuenta de la lista no cambia lo
     * guardado.
     */
    @Test
    public void testListarEntregaCopias() {
        System.out.println("listar entrega copias");
        instance.guardarTodas(cuentas);
        ArrayList<Cuenta> result = instance.listar();
        result.get(0).retirar(20000.0);
        assertEquals(120000.0, instance.listar().get(0).getSaldo(), 0.001);
    }

    /**
     * Test of guardarTodas method, of class CuentaMemoriaDAO.
     */
    @Test
    public void testGuardarTodas() {
        System.out.println("guardarTodas");
        ArrayList<Cuenta> nuevas = cuentas;
        instance.guardarTodas(nuevas);

        nuevas.add(new CuentaAhorro("A-002", "301220788", 75000.0, 0.04));
        assertEquals(2, instance.listar().size());

        instance.guardarTodas(nuevas);
        assertEquals(3, instance.listar().size());
        assertEquals(75000.0, instance.listar().get(2).getSaldo(), 0.001);
    }

}
