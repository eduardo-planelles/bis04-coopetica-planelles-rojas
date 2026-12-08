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
public class AsociadoTest {

    private Asociado instance;

    public AsociadoTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new Asociado("118450236", "Juana Pereira Gomez", 350000);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getCedula method, of class Asociado.
     */
    @Test
    public void testGetCedula() {
        System.out.println("getCedula");
        String expResult = "118450236";
        String result = instance.getCedula();
        assertEquals(expResult, result);
    }

    /**
     * Test of getNombre method, of class Asociado.
     */
    @Test
    public void testGetNombre() {
        System.out.println("getNombre");
        String expResult = "Juana Pereira Gomez";
        String result = instance.getNombre();
        assertEquals(expResult, result);
    }

    /**
     * Test of getSaldoAportes method, of class Asociado.
     */
    @Test
    public void testGetSaldoAportes() {
        System.out.println("getSaldoAportes");
        double expResult = 350000.0;
        double result = instance.getSaldoAportes();
        assertEquals(expResult, result, 0.001);
    }

    /**
     * Test of setSaldoAportes method, of class Asociado.
     */
    @Test
    public void testSetSaldoAportes() {
        System.out.println("setSaldoAportes");
        double saldoAportes = 400000.0;
        instance.setSaldoAportes(saldoAportes);
        assertEquals(400000.0, instance.getSaldoAportes(), 0.001);
    }

    /**
     * Test of setNombre method, of class Asociado.
     */
    @Test
    public void testSetNombre() {
        System.out.println("setNombre");
        String nombre = "Juana Pereira Mora";
        instance.setNombre(nombre);
        assertEquals("Juana Pereira Mora", instance.getNombre());
    }

    /**
     * Test of setCedula method, of class Asociado.
     */
    @Test
    public void testSetCedula() {
        System.out.println("setCedula");
        String cedula = "118450237";
        instance.setCedula(cedula);
        assertEquals("118450237", instance.getCedula());
    }

    /**
     * Test of toString method, of class Asociado.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expResult = "Asociado{cedula=118450236, nombre=Juana Pereira Gomez, saldoAportes=350000.0}";
        String result = instance.toString();
        assertEquals(expResult, result);
    }

    /**
     * Test of depositarAporte method, of class Asociado.
     */
    @Test
    public void testDepositarAporte() {
        System.out.println("depositarAporte");
        double monto = 50000.0;
        instance.depositarAporte(monto);
        assertEquals(400000.0, instance.getSaldoAportes(), 0.001);

        instance.depositarAporte(1250.50);
        assertEquals(401250.50, instance.getSaldoAportes(), 0.001);
    }

    /**
     * Un aporte en cero o negativo se rechaza y el saldo no cambia.
     */
    @Test
    public void testDepositarAporteMontoInvalido() {
        System.out.println("depositarAporte con monto invalido");
        assertThrows(IllegalArgumentException.class, () -> instance.depositarAporte(0));
        assertThrows(IllegalArgumentException.class, () -> instance.depositarAporte(-100));
        assertThrows(IllegalArgumentException.class, () -> instance.depositarAporte(Double.NaN));
        assertEquals(350000.0, instance.getSaldoAportes(), 0.001);
    }

}
