/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.modelo;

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
public class CuentaCorrienteTest {

    private CuentaCorriente instance;

    public CuentaCorrienteTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new CuentaCorriente("C-001", "206730415", 50000.0, 20000.0);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getLimiteSobregiro method, of class CuentaCorriente.
     */
    @Test
    public void testGetLimiteSobregiro() {
        System.out.println("getLimiteSobregiro");
        double expResult = 20000.0;
        double result = instance.getLimiteSobregiro();
        assertEquals(expResult, result, 0.001);
    }

    /**
     * Test of retirar method, of class CuentaCorriente.
     */
    @Test
    public void testRetirar() {
        System.out.println("retirar");
        double monto = 60000.0;
        boolean result = instance.retirar(monto);
        assertTrue(result);
        assertEquals(-10000.0, instance.getSaldo(), 0.001);

        assertTrue(instance.retirar(10000.0));
        assertEquals(-20000.0, instance.getSaldo(), 0.001);
    }

    /**
     * No se puede pasar del limite de sobregiro.
     */
    @Test
    public void testRetirarPasaLimite() {
        System.out.println("retirar pasando el limite");
        assertFalse(instance.retirar(70000.01));
        assertFalse(instance.retirar(0.0));
        assertEquals(50000.0, instance.getSaldo(), 0.001);
    }

    /**
     * Test of getTipo method, of class CuentaCorriente.
     */
    @Test
    public void testGetTipo() {
        System.out.println("getTipo");
        String expResult = "Corriente";
        String result = instance.getTipo();
        assertEquals(expResult, result);
    }

    /**
     * Test of toString method, of class CuentaCorriente.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expResult = "Corriente C-001 - asociado 206730415 - saldo 50000.0 - sobregiro 20000.0";
        String result = instance.toString();
        assertEquals(expResult, result);
    }

    /**
     * El saldo inicial no puede estar por debajo del sobregiro permitido.
     */
    @Test
    public void testConstructorDatosInvalidos() {
        System.out.println("constructor con datos invalidos");
        assertThrows(IllegalArgumentException.class, () -> new CuentaCorriente("C-002", "206730415", -30000.0, 20000.0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaCorriente("C-002", "206730415", 1000.0, -1.0));
    }

}
