/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.modelo;

import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.SaldoInsuficienteException;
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

    private Sucursal central;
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
        central = new Sucursal("S01", "San Jose Central");
        instance = new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000);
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
     * Test of getNumeroAsociado method, of class Asociado.
     */
    @Test
    public void testGetNumeroAsociado() {
        System.out.println("getNumeroAsociado");
        assertEquals("1001", instance.getNumeroAsociado());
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
     * Test of getSucursal method, of class Asociado.
     */
    @Test
    public void testGetSucursal() {
        System.out.println("getSucursal");
        assertEquals(central, instance.getSucursal());
        assertEquals("San Jose Central", instance.getSucursal().getNombre());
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
     * Test of setSucursal method, of class Asociado.
     */
    @Test
    public void testSetSucursal() {
        System.out.println("setSucursal");
        Sucursal heredia = new Sucursal("S02", "Heredia");
        instance.setSucursal(heredia);
        assertEquals("S02", instance.getSucursal().getCodigo());
    }

    /**
     * Un asociado siempre pertenece a una sucursal.
     */
    @Test
    public void testSinSucursal() {
        System.out.println("asociado sin sucursal");
        assertThrows(IllegalArgumentException.class, () -> new Asociado("206730415", "1002", "Jose Luis Perez", null, 0));
        assertThrows(IllegalArgumentException.class, () -> instance.setSucursal(null));
        assertEquals(central, instance.getSucursal());
    }

    /**
     * Test of toString method, of class Asociado.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expResult = "Asociado{cedula=118450236, numero=1001, nombre=Juana Pereira Gomez, sucursal=S01, saldoAportes=350000.0}";
        String result = instance.toString();
        assertEquals(expResult, result);
    }

    /**
     * Test of equals method, of class Asociado.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Asociado mismaCedula = new Asociado("118450236", "2002", "Otro Nombre", new Sucursal("S02", "Heredia"), 0);
        Asociado otraCedula = new Asociado("206730415", "1001", "Juana Pereira Gomez", central, 350000);
        assertTrue(instance.equals(mismaCedula));
        assertFalse(instance.equals(otraCedula));
        assertFalse(instance.equals(null));
        assertEquals(instance.hashCode(), mismaCedula.hashCode());
    }

    /**
     * Test of depositarAporte method, of class Asociado.
     */
    @Test
    public void testDepositarAporte() throws Exception {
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
        assertThrows(MontoInvalidoException.class, () -> instance.depositarAporte(0));
        assertThrows(MontoInvalidoException.class, () -> instance.depositarAporte(-100));
        assertThrows(MontoInvalidoException.class, () -> instance.depositarAporte(Double.NaN));
        assertEquals(350000.0, instance.getSaldoAportes(), 0.001);
    }

    /**
     * Test of retirarAporte method, of class Asociado.
     */
    @Test
    public void testRetirarAporte() throws Exception {
        System.out.println("retirarAporte");
        instance.retirarAporte(50000.0);
        assertEquals(300000.0, instance.getSaldoAportes(), 0.001);

        instance.retirarAporte(300000.0);
        assertEquals(0.0, instance.getSaldoAportes(), 0.001);
    }

    /**
     * Un retiro no puede dejar el saldo de aportes en negativo.
     */
    @Test
    public void testRetirarAporteInvalido() {
        System.out.println("retirarAporte invalido");
        assertThrows(SaldoInsuficienteException.class, () -> instance.retirarAporte(350000.01));
        assertThrows(MontoInvalidoException.class, () -> instance.retirarAporte(0));
        assertThrows(MontoInvalidoException.class, () -> instance.retirarAporte(-10));
        assertEquals(350000.0, instance.getSaldoAportes(), 0.001);
    }

}
