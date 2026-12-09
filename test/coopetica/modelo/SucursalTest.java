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
public class SucursalTest {

    private Sucursal instance;

    public SucursalTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new Sucursal(" S01 ", "San Jose Central");
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getCodigo method, of class Sucursal.
     */
    @Test
    public void testGetCodigo() {
        System.out.println("getCodigo");
        assertEquals("S01", instance.getCodigo());
    }

    /**
     * Test of getNombre method, of class Sucursal.
     */
    @Test
    public void testGetNombre() {
        System.out.println("getNombre");
        assertEquals("San Jose Central", instance.getNombre());
    }

    /**
     * Test of setNombre method, of class Sucursal.
     */
    @Test
    public void testSetNombre() {
        System.out.println("setNombre");
        instance.setNombre("San Jose Centro");
        assertEquals("San Jose Centro", instance.getNombre());
        assertThrows(IllegalArgumentException.class, () -> instance.setNombre(""));
        assertThrows(IllegalArgumentException.class, () -> instance.setNombre("San Jose, Centro"));
        assertEquals("San Jose Centro", instance.getNombre());
    }

    /**
     * El codigo es obligatorio y no puede llevar comas (se guarda en un
     * archivo separado por comas).
     */
    @Test
    public void testConstructorDatosInvalidos() {
        System.out.println("constructor con datos invalidos");
        assertThrows(IllegalArgumentException.class, () -> new Sucursal("", "Heredia"));
        assertThrows(IllegalArgumentException.class, () -> new Sucursal(null, "Heredia"));
        assertThrows(IllegalArgumentException.class, () -> new Sucursal("S,02", "Heredia"));
        assertThrows(IllegalArgumentException.class, () -> new Sucursal("S02", null));
    }

    /**
     * Test of equals method, of class Sucursal.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        assertTrue(instance.equals(new Sucursal("S01", "Otro nombre")));
        assertFalse(instance.equals(new Sucursal("S02", "San Jose Central")));
        assertFalse(instance.equals(null));
        assertEquals(instance.hashCode(), new Sucursal("S01", "Otro nombre").hashCode());
    }

    /**
     * Test of isActivo and setActivo methods, of class Sucursal.
     */
    @Test
    public void testActivo() {
        System.out.println("activo");
        assertTrue(instance.isActivo());
        instance.setActivo(false);
        assertFalse(instance.isActivo());
        assertFalse(new Sucursal("S02", "Heredia", false).isActivo());
    }

    /**
     * Test of toString method, of class Sucursal.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        assertEquals("S01 - San Jose Central", instance.toString());
    }

}
