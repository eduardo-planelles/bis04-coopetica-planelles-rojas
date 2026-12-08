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
 * Prueba las dos formas de calcular el interes (patron Estrategia).
 *
 * @author Eduardo Planelles
 */
public class TasaInteresTest {

    private TasaInteres simple;
    private TasaInteres compuesto;

    public TasaInteresTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        simple = new InteresSimple();
        compuesto = new InteresCompuesto();
    }

    @After
    public void tearDown() {
        simple = null;
        compuesto = null;
    }

    /**
     * Test of calcularTotal method, of class InteresSimple.
     */
    @Test
    public void testCalcularTotalSimple() {
        System.out.println("calcularTotal simple");
        assertEquals(1344000.0, simple.calcularTotal(1200000.0, 12, 0.12), 0.01);
        assertEquals(1300000.0, simple.calcularTotal(1000000.0, 36, 0.10), 0.01);
    }

    /**
     * Test of calcularTotal method, of class InteresCompuesto.
     */
    @Test
    public void testCalcularTotalCompuesto() {
        System.out.println("calcularTotal compuesto");
        assertEquals(1352190.04, compuesto.calcularTotal(1200000.0, 12, 0.12), 0.01);
        assertEquals(1348181.84, compuesto.calcularTotal(1000000.0, 36, 0.10), 0.01);
    }

    /**
     * Con tasa cero los dos devuelven el mismo monto prestado.
     */
    @Test
    public void testTasaCero() {
        System.out.println("tasa cero");
        assertEquals(500000.0, simple.calcularTotal(500000.0, 12, 0.0), 0.01);
        assertEquals(500000.0, compuesto.calcularTotal(500000.0, 12, 0.0), 0.01);
    }

    /**
     * Polimorfismo: la misma llamada da resultados distintos segun la clase.
     * El compuesto siempre cobra mas que el simple con la misma tasa.
     */
    @Test
    public void testPolimorfismo() {
        System.out.println("polimorfismo");
        TasaInteres[] tipos = {simple, compuesto};
        double[] esperados = {1344000.0, 1352190.04};
        for (int i = 0; i < tipos.length; i++) {
            assertEquals(tipos[i].getCodigo(), esperados[i], tipos[i].calcularTotal(1200000.0, 12, 0.12), 0.01);
        }
        assertTrue(compuesto.calcularTotal(1200000.0, 60, 0.12) > simple.calcularTotal(1200000.0, 60, 0.12));
    }

    /**
     * Test of getCodigo and toString methods.
     */
    @Test
    public void testGetCodigo() {
        System.out.println("getCodigo");
        assertEquals("SIMPLE", simple.getCodigo());
        assertEquals("COMPUESTO", compuesto.getCodigo());
        assertEquals("Interes simple", simple.toString());
        assertEquals("Interes compuesto", compuesto.toString());
    }

}
