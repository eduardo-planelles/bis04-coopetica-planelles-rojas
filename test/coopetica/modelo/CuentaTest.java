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
public class CuentaTest {

    private Cuenta instance;

    public CuentaTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new CuentaImpl(" P-001 ", "118450236", 1000.0);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of getNumero method, of class Cuenta.
     */
    @Test
    public void testGetNumero() {
        System.out.println("getNumero");
        String expResult = "P-001";
        String result = instance.getNumero();
        assertEquals(expResult, result);
    }

    /**
     * Test of getCedulaAsociado method, of class Cuenta.
     */
    @Test
    public void testGetCedulaAsociado() {
        System.out.println("getCedulaAsociado");
        String expResult = "118450236";
        String result = instance.getCedulaAsociado();
        assertEquals(expResult, result);
    }

    /**
     * Test of getSaldo method, of class Cuenta.
     */
    @Test
    public void testGetSaldo() {
        System.out.println("getSaldo");
        double expResult = 1000.0;
        double result = instance.getSaldo();
        assertEquals(expResult, result, 0.001);
    }

    /**
     * Test of setSaldo method, of class Cuenta.
     */
    @Test
    public void testSetSaldo() {
        System.out.println("setSaldo");
        double saldo = 2500.0;
        instance.setSaldo(saldo);
        assertEquals(2500.0, instance.getSaldo(), 0.001);
    }

    /**
     * Test of montoValido method, of class Cuenta.
     */
    @Test
    public void testMontoValido() {
        System.out.println("montoValido");
        assertTrue(instance.montoValido(100.0));
        assertTrue(instance.montoValido(0.01));
        assertFalse(instance.montoValido(0.0));
        assertFalse(instance.montoValido(-5.0));
        assertFalse(instance.montoValido(Double.NaN));
        assertFalse(instance.montoValido(Double.POSITIVE_INFINITY));
    }

    /**
     * Test of depositar method, of class Cuenta.
     */
    @Test
    public void testDepositar() {
        System.out.println("depositar");
        double monto = 500.0;
        instance.depositar(monto);
        assertEquals(1500.0, instance.getSaldo(), 0.001);
    }

    /**
     * Un deposito en cero o negativo se rechaza y el saldo no cambia.
     */
    @Test
    public void testDepositarMontoInvalido() {
        System.out.println("depositar con monto invalido");
        assertThrows(IllegalArgumentException.class, () -> instance.depositar(0));
        assertThrows(IllegalArgumentException.class, () -> instance.depositar(-200));
        assertEquals(1000.0, instance.getSaldo(), 0.001);
    }

    /**
     * Test of retirar method, of class Cuenta.
     */
    @Test
    public void testRetirar() {
        System.out.println("retirar");
        assertTrue(instance.retirar(400.0));
        assertEquals(600.0, instance.getSaldo(), 0.001);

        assertFalse(instance.retirar(5000.0));
        assertEquals(600.0, instance.getSaldo(), 0.001);
    }

    /**
     * Test of getTipo method, of class Cuenta.
     */
    @Test
    public void testGetTipo() {
        System.out.println("getTipo");
        String expResult = "Prueba";
        String result = instance.getTipo();
        assertEquals(expResult, result);
    }

    /**
     * Test of equals method, of class Cuenta.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Cuenta mismoNumero = new CuentaImpl("P-001", "206730415", 99.0);
        Cuenta otroNumero = new CuentaImpl("P-002", "118450236", 1000.0);
        assertTrue(instance.equals(instance));
        assertTrue(instance.equals(mismoNumero));
        assertFalse(instance.equals(otroNumero));
        assertFalse(instance.equals(null));
        assertFalse(instance.equals("P-001"));
    }

    /**
     * Test of hashCode method, of class Cuenta.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Cuenta mismoNumero = new CuentaImpl("P-001", "206730415", 99.0);
        int expResult = mismoNumero.hashCode();
        int result = instance.hashCode();
        assertEquals(expResult, result);
    }

    /**
     * Test of toString method, of class Cuenta.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expResult = "Prueba P-001 - asociado 118450236 - saldo 1000.0";
        String result = instance.toString();
        assertEquals(expResult, result);
    }

    /**
     * El constructor rechaza datos que no se pueden guardar en el archivo.
     */
    @Test
    public void testConstructorDatosInvalidos() {
        System.out.println("constructor con datos invalidos");
        assertThrows(IllegalArgumentException.class, () -> new CuentaImpl("", "118450236", 0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaImpl("P,003", "118450236", 0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaImpl("P-003", null, 0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaImpl("P-003", "118450236", Double.NaN));
    }

    public class CuentaImpl extends Cuenta {

        public CuentaImpl(String numero, String cedulaAsociado, double saldo) {
            super(numero, cedulaAsociado, saldo);
        }

        public boolean retirar(double monto) {
            if (!montoValido(monto) || monto > getSaldo()) {
                return false;
            }
            setSaldo(getSaldo() - monto);
            return true;
        }

        public String getTipo() {
            return "Prueba";
        }
    }

}
