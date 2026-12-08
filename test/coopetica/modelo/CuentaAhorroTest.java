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
public class CuentaAhorroTest {

    private CuentaAhorro instance;

    public CuentaAhorroTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new CuentaAhorro("A-001", "118450236", 120000.0, 0.05);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getTasaInteres method, of class CuentaAhorro.
     */
    @Test
    public void testGetTasaInteres() {
        System.out.println("getTasaInteres");
        double expResult = 0.05;
        double result = instance.getTasaInteres();
        assertEquals(expResult, result, 0.0001);
    }

    /**
     * Test of calcularInteresMensual method, of class CuentaAhorro.
     */
    @Test
    public void testCalcularInteresMensual() {
        System.out.println("calcularInteresMensual");
        double expResult = 500.0;
        double result = instance.calcularInteresMensual();
        assertEquals(expResult, result, 0.001);
    }

    /**
     * Test of retirar method, of class CuentaAhorro.
     */
    @Test
    public void testRetirar() {
        System.out.println("retirar");
        double monto = 20000.0;
        boolean result = instance.retirar(monto);
        assertTrue(result);
        assertEquals(100000.0, instance.getSaldo(), 0.001);

        assertTrue(instance.retirar(100000.0));
        assertEquals(0.0, instance.getSaldo(), 0.001);
    }

    /**
     * La cuenta de ahorro no permite quedar en negativo.
     */
    @Test
    public void testRetirarSinFondos() {
        System.out.println("retirar sin fondos");
        assertFalse(instance.retirar(200000.0));
        assertFalse(instance.retirar(0.0));
        assertFalse(instance.retirar(-50.0));
        assertEquals(120000.0, instance.getSaldo(), 0.001);
    }

    /**
     * Test of getTipo method, of class CuentaAhorro.
     */
    @Test
    public void testGetTipo() {
        System.out.println("getTipo");
        String expResult = "Ahorro";
        String result = instance.getTipo();
        assertEquals(expResult, result);
    }

    /**
     * Test of toString method, of class CuentaAhorro.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expResult = "Ahorro A-001 - asociado 118450236 - saldo 120000.0 - interes mensual 500";
        String result = instance.toString();
        assertEquals(expResult, result);
    }

    /**
     * No se puede abrir una cuenta de ahorro con saldo o tasa negativos.
     */
    @Test
    public void testConstructorDatosInvalidos() {
        System.out.println("constructor con datos invalidos");
        assertThrows(IllegalArgumentException.class, () -> new CuentaAhorro("A-002", "118450236", -1.0, 0.05));
        assertThrows(IllegalArgumentException.class, () -> new CuentaAhorro("A-002", "118450236", 1000.0, -0.01));
    }

}
