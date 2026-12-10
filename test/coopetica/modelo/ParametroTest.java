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
public class ParametroTest {

    private Parametro instance;

    public ParametroTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new Parametro(Parametro.LIMITE_SOBREGIRO, 100000.0);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getTipo, getValor and getDescripcion methods, of class Parametro.
     */
    @Test
    public void testGetters() {
        System.out.println("getters");
        assertEquals(Parametro.LIMITE_SOBREGIRO, instance.getTipo());
        assertEquals(100000.0, instance.getValor(), 0.001);
        assertEquals("Limite de sobregiro (cuenta corriente)", instance.getDescripcion());
        assertEquals("Tasa anual interes simple (prestamos)", new Parametro(Parametro.TASA_SIMPLE, 0.12).getDescripcion());
        assertEquals("Tasa anual cuenta de ahorro (cuentas)", new Parametro(Parametro.TASA_AHORRO, 0.03).getDescripcion());
        assertTrue(new Parametro(Parametro.TASA_AHORRO, 0.03).esTasa());
    }

    /**
     * El tipo debe existir y el valor no puede ser negativo.
     */
    @Test
    public void testDatosInvalidos() {
        System.out.println("datos invalidos");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Parametro(Parametro.LIMITE_SOBREGIRO, -1));
        assertEquals("El limite de sobregiro no puede ser negativo.", e.getMessage());
        e = assertThrows(IllegalArgumentException.class, () -> new Parametro(Parametro.TASA_COMPUESTO, -0.01));
        assertEquals("La tasa de interes no puede ser negativa.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Parametro("OTRO", 1));
        assertThrows(IllegalArgumentException.class, () -> new Parametro(null, 1));
    }

    /**
     * Test of isActivo, setActivo and esTasa methods, of class Parametro.
     */
    @Test
    public void testActivo() {
        System.out.println("activo");
        assertTrue(instance.isActivo());
        instance.setActivo(false);
        assertFalse(instance.isActivo());
        assertFalse(new Parametro(Parametro.TASA_SIMPLE, 0.12, false).isActivo());
        assertFalse(instance.esTasa());
        assertTrue(new Parametro(Parametro.TASA_COMPUESTO, 0.12).esTasa());
    }

    /**
     * Test of tipoDeTasa method, of class Parametro.
     */
    @Test
    public void testTipoDeTasa() {
        System.out.println("tipoDeTasa");
        assertEquals(Parametro.TASA_SIMPLE, Parametro.tipoDeTasa(new InteresSimple()));
        assertEquals(Parametro.TASA_COMPUESTO, Parametro.tipoDeTasa(new InteresCompuesto()));
    }

    /**
     * Test of equals method, of class Parametro.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        assertTrue(instance.equals(new Parametro(Parametro.LIMITE_SOBREGIRO, 100000.0)));
        assertFalse(instance.equals(new Parametro(Parametro.LIMITE_SOBREGIRO, 50000.0)));
        assertFalse(instance.equals(new Parametro(Parametro.TASA_SIMPLE, 100000.0)));
        assertEquals(instance.hashCode(), new Parametro(Parametro.LIMITE_SOBREGIRO, 100000.0).hashCode());
    }

}
