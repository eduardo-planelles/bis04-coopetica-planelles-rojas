/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.datos.CuentaMemoriaDAO;
import coopetica.datos.SucursalArchivoDAO;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Sucursal;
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
 *
 * @author Eduardo Planelles
 */
public class CuentaServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private CuentaServicio instance;

    public CuentaServicioTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        SucursalArchivoDAO daoSucursales = new SucursalArchivoDAO(new File(carpeta.getRoot(), "sucursales.txt").getPath());
        SucursalServicio sucursales = new SucursalServicio(daoSucursales);
        Sucursal central = new Sucursal("S01", "San Jose Central");
        sucursales.registrar(central);

        AsociadoArchivoDAO daoAsociados = new AsociadoArchivoDAO(new File(carpeta.getRoot(), "asociados.txt").getPath(), daoSucursales);
        AsociadoServicio asociados = new AsociadoServicio(daoAsociados, sucursales);
        asociados.registrar(new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000.0));
        asociados.registrar(new Asociado("206730415", "1002", "Jose Luis Perez", central, 128500.0));

        CuentaMemoriaDAO repositorio = new CuentaMemoriaDAO();
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        cuentas.add(new CuentaAhorro("A-001", "118450236", 120000.0, 0.05));
        cuentas.add(new CuentaCorriente("C-001", "206730415", 50000.0, 20000.0));
        repositorio.guardarTodas(cuentas);

        instance = new CuentaServicio(repositorio, asociados);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of listar method, of class CuentaServicio.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        ArrayList<Cuenta> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("A-001", result.get(0).getNumero());
        assertEquals("C-001", result.get(1).getNumero());
    }

    /**
     * Test of buscar method, of class CuentaServicio.
     */
    @Test
    public void testBuscar() throws Exception {
        System.out.println("buscar");
        String numero = "C-001";
        Cuenta result = instance.buscar(numero);
        assertNotNull(result);
        assertEquals("206730415", result.getCedulaAsociado());
        assertEquals(50000.0, result.getSaldo(), 0.001);

        assertNull(instance.buscar("Z-999"));
    }

    /**
     * Test of siguienteNumero method, of class CuentaServicio.
     */
    @Test
    public void testSiguienteNumero() throws Exception {
        System.out.println("siguienteNumero");
        assertEquals("A-002", instance.siguienteNumero(CuentaServicio.TIPO_AHORRO));
        assertEquals("C-002", instance.siguienteNumero(CuentaServicio.TIPO_CORRIENTE));

        assertEquals("OK", instance.abrir("A", "A-007", "206730415", "1000", "0.04"));
        assertEquals("A-008", instance.siguienteNumero(CuentaServicio.TIPO_AHORRO));
        assertEquals("C-002", instance.siguienteNumero(CuentaServicio.TIPO_CORRIENTE));
    }

    /**
     * Test of abrir method, of class CuentaServicio.
     */
    @Test
    public void testAbrir() throws Exception {
        System.out.println("abrir");
        String result = instance.abrir("A", "A-002", "206730415", "25000", "0.04");
        assertEquals("OK", result);
        Cuenta nueva = instance.buscar("A-002");
        assertTrue(nueva instanceof CuentaAhorro);
        assertEquals(25000.0, nueva.getSaldo(), 0.001);
        assertEquals(0.04, ((CuentaAhorro) nueva).getTasaInteres(), 0.0001);

        result = instance.abrir("C", "C-002", "118450236", "0", "10000");
        assertEquals("OK", result);
        assertTrue(instance.buscar("C-002") instanceof CuentaCorriente);
        assertEquals(4, instance.listar().size());
    }

    /**
     * Mensajes de abrir cuando los datos no son validos; no se agrega ninguna
     * cuenta.
     */
    @Test
    public void testAbrirDatosInvalidos() throws Exception {
        System.out.println("abrir con datos invalidos");
        assertEquals("El numero de cuenta y la cedula son obligatorios.",
                instance.abrir("A", "", "118450236", "1000", "0.05"));
        assertEquals("No se puede registrar para la cedula 118450236 un tipo de cuenta inexistente (X)."
                + " Los tipos validos son A (ahorro) y C (corriente).",
                instance.abrir("X", "X-001", "118450236", "1000", "0.05"));
        assertEquals("El monto y el dato adicional deben ser numeros.",
                instance.abrir("A", "A-003", "118450236", "mil", "0.05"));
        assertEquals("El monto inicial no puede ser negativo.",
                instance.abrir("A", "A-003", "118450236", "-100", "0.05"));
        assertEquals("La tasa de interes no puede ser negativa.",
                instance.abrir("A", "A-003", "118450236", "1000", "-0.05"));
        assertEquals("El limite de sobregiro no puede ser negativo.",
                instance.abrir("C", "C-003", "118450236", "1000", "-5000"));
        assertEquals("No se puede abrir la cuenta A-003: no existe un asociado con la cedula 999999999.",
                instance.abrir("A", "A-003", "999999999", "1000", "0.05"));
        assertEquals("Ya existe una cuenta con ese numero.",
                instance.abrir("A", "A-001", "118450236", "1000", "0.05"));
        assertEquals(2, instance.listar().size());
    }

    /**
     * Sin registro de asociados no se puede validar la cedula.
     */
    @Test
    public void testAbrirSinAsociados() throws Exception {
        System.out.println("abrir sin registro de asociados");
        CuentaServicio sinAsociados = new CuentaServicio(new CuentaMemoriaDAO());
        assertEquals("No se puede validar la cedula 118450236: este servicio se creo sin registro de asociados.",
                sinAsociados.abrir("A", "A-001", "118450236", "1000", "0.05"));
    }

    /**
     * Test of esTipoValido method, of class CuentaServicio.
     */
    @Test
    public void testEsTipoValido() {
        System.out.println("esTipoValido");
        assertTrue(instance.esTipoValido("A"));
        assertTrue(instance.esTipoValido("C"));
        assertFalse(instance.esTipoValido("a"));
        assertFalse(instance.esTipoValido("X"));
        assertFalse(instance.esTipoValido(null));
    }

    /**
     * Test of errorMonto method, of class CuentaServicio.
     */
    @Test
    public void testErrorMonto() {
        System.out.println("errorMonto");
        assertNull(instance.errorMonto("1500.50"));
        assertNull(instance.errorMonto(" 200 "));
        assertEquals("Escriba el monto con punto decimal, por ejemplo 1500.50.", instance.errorMonto(""));
        assertEquals("Escriba el monto con punto decimal, por ejemplo 1500.50.", instance.errorMonto(null));
        assertEquals("Use punto decimal y sin separadores de miles, por ejemplo 1500.50.", instance.errorMonto("1,500"));
        assertEquals("El monto debe ser un numero con punto decimal, por ejemplo 1500.50.", instance.errorMonto("abc"));
        assertEquals("El monto debe ser finito y mayor que cero.", instance.errorMonto("0"));
        assertEquals("El monto debe ser finito y mayor que cero.", instance.errorMonto("-5"));
        assertEquals("El monto debe ser finito y mayor que cero.", instance.errorMonto("Infinity"));
    }

    /**
     * Test of retirar method, of class CuentaServicio.
     */
    @Test
    public void testRetirar_String_String() throws Exception {
        System.out.println("retirar");
        assertEquals("OK", instance.retirar("A-001", "20000"));
        assertEquals(100000.0, instance.buscar("A-001").getSaldo(), 0.001);

        assertEquals("OK", instance.retirar("C-001", "60000"));
        assertEquals(-10000.0, instance.buscar("C-001").getSaldo(), 0.001);

        assertEquals("Fondos insuficientes: el saldo de la cuenta A-001 no cambio.", instance.retirar("A-001", "500000"));
        assertEquals(100000.0, instance.buscar("A-001").getSaldo(), 0.001);

        assertEquals("No existe esa cuenta.", instance.retirar("Z-999", "100"));
        assertEquals("El numero de cuenta es obligatorio.", instance.retirar("", "100"));
        assertEquals("El monto debe ser un numero con punto decimal, por ejemplo 1500.50.", instance.retirar("A-001", "abc"));
    }

    /**
     * Test of depositar method, of class CuentaServicio.
     */
    @Test
    public void testDepositar_String_String() throws Exception {
        System.out.println("depositar");
        assertEquals("OK", instance.depositar("C-001", "15000.50"));
        assertEquals(65000.50, instance.buscar("C-001").getSaldo(), 0.001);

        assertEquals("No existe esa cuenta.", instance.depositar("Z-999", "100"));
        assertEquals("El numero de cuenta es obligatorio.", instance.depositar(null, "100"));
        assertEquals("El monto debe ser finito y mayor que cero.", instance.depositar("C-001", "0"));
        assertEquals(65000.50, instance.buscar("C-001").getSaldo(), 0.001);
    }

    /**
     * Test of depositar method, of class CuentaServicio.
     */
    @Test
    public void testDepositar_3args() throws Exception {
        System.out.println("depositar");
        assertEquals("OK", instance.depositar("118450236", "A-001", "5000"));
        assertEquals(125000.0, instance.buscar("A-001").getSaldo(), 0.001);

        assertEquals("No se puede depositar en la cuenta A-001: la cuenta no pertenece al asociado con la cedula 206730415.",
                instance.depositar("206730415", "A-001", "5000"));
        assertEquals("No se puede depositar en la cuenta A-001: no existe un asociado con la cedula 999999999.",
                instance.depositar("999999999", "A-001", "5000"));
        assertEquals("No se puede depositar en la cuenta Z-999 para la cedula 118450236: la cuenta no existe.",
                instance.depositar("118450236", "Z-999", "5000"));
        assertEquals(125000.0, instance.buscar("A-001").getSaldo(), 0.001);
    }

    /**
     * Test of retirar method, of class CuentaServicio.
     */
    @Test
    public void testRetirar_3args() throws Exception {
        System.out.println("retirar");
        assertEquals("OK", instance.retirar("206730415", "C-001", "10000"));
        assertEquals(40000.0, instance.buscar("C-001").getSaldo(), 0.001);

        assertEquals("No se puede retirar de la cuenta C-001: la cuenta no pertenece al asociado con la cedula 118450236.",
                instance.retirar("118450236", "C-001", "100"));
        assertEquals("La cedula y el numero de cuenta son obligatorios.",
                instance.retirar("", "C-001", "100"));
        assertEquals(40000.0, instance.buscar("C-001").getSaldo(), 0.001);
    }

    /**
     * Test of totalDepositado method, of class CuentaServicio.
     */
    @Test
    public void testTotalDepositado() throws Exception {
        System.out.println("totalDepositado");
        assertEquals(170000.0, instance.totalDepositado(), 0.001);

        instance.retirar("C-001", "60000");
        assertEquals(110000.0, instance.totalDepositado(), 0.001);
    }

    /**
     * Test of totalAhorro method, of class CuentaServicio.
     */
    @Test
    public void testTotalAhorro() throws Exception {
        System.out.println("totalAhorro");
        assertEquals(120000.0, instance.totalAhorro(), 0.001);

        instance.abrir("A", "A-002", "206730415", "25000", "0.04");
        assertEquals(145000.0, instance.totalAhorro(), 0.001);
    }

    /**
     * Test of totalCorriente method, of class CuentaServicio.
     */
    @Test
    public void testTotalCorriente() throws Exception {
        System.out.println("totalCorriente");
        assertEquals(50000.0, instance.totalCorriente(), 0.001);

        instance.retirar("C-001", "60000");
        assertEquals(-10000.0, instance.totalCorriente(), 0.001);
    }

    /**
     * Test of listarPorAsociado method, of class CuentaServicio.
     */
    @Test
    public void testListarPorAsociado() throws Exception {
        System.out.println("listarPorAsociado");
        ArrayList<Cuenta> result = instance.listarPorAsociado("118450236");
        assertEquals(1, result.size());
        assertEquals("A-001", result.get(0).getNumero());

        instance.abrir("C", "C-002", "118450236", "0", "10000");
        assertEquals(2, instance.listarPorAsociado("118450236").size());
        assertEquals(0, instance.listarPorAsociado("999999999").size());
    }

}
