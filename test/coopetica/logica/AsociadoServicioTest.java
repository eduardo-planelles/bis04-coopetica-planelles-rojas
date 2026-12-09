/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.datos.SucursalArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.SaldoInsuficienteException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import java.io.File;
import java.io.IOException;
import java.util.List;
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
public class AsociadoServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private Sucursal central;
    private Sucursal heredia;
    private AsociadoServicio instance;

    public AsociadoServicioTest() {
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
        central = new Sucursal("S01", "San Jose Central");
        heredia = new Sucursal("S02", "Heredia");
        sucursales.registrar(central);
        sucursales.registrar(heredia);

        AsociadoArchivoDAO dao = new AsociadoArchivoDAO(new File(carpeta.getRoot(), "asociados.txt").getPath(), daoSucursales);
        instance = new AsociadoServicio(dao, sucursales);
        instance.registrar(new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000.0));
        instance.registrar(new Asociado("206730415", "1002", "Jose Luis Perez", heredia, 128500.0));
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of listar method, of class AsociadoServicio.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        List<Asociado> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("Juana Pereira Gomez", result.get(0).getNombre());
        assertEquals("206730415", result.get(1).getCedula());
    }

    /**
     * Test of registrar method, of class AsociadoServicio.
     */
    @Test
    public void testRegistrar() throws Exception {
        System.out.println("registrar");
        Asociado a = new Asociado("301220788", "1003", "Jaime Soto Vega", central, 75000.0);
        String expResult = "OK";
        String result = instance.registrar(a);
        assertEquals(expResult, result);
        assertEquals(3, instance.listar().size());
    }

    /**
     * Test of siguienteNumero method, of class AsociadoServicio.
     */
    @Test
    public void testSiguienteNumero() throws Exception {
        System.out.println("siguienteNumero");
        assertEquals("1003", instance.siguienteNumero());
        instance.registrar(new Asociado("301220788", "1010", "Jaime Soto Vega", central, 75000.0));
        assertEquals("1011", instance.siguienteNumero());
    }

    /**
     * La cedula no se puede repetir.
     */
    @Test
    public void testRegistrarCedulaRepetida() throws Exception {
        System.out.println("registrar con cedula repetida");
        Asociado a = new Asociado("118450236", "1009", "Otra Persona", central, 1000.0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> instance.registrar(a));
        assertEquals("La cedula ya existe", e.getMessage());
        assertEquals(2, instance.listar().size());
    }

    /**
     * El numero de asociado no se puede repetir y solo lleva digitos.
     */
    @Test
    public void testRegistrarNumeroAsociadoInvalido() throws Exception {
        System.out.println("registrar con numero de asociado invalido");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220788", "1001", "Jaime Soto Vega", central, 0)));
        assertEquals("El numero de asociado ya existe", e.getMessage());
        e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220788", "A-10", "Jaime Soto Vega", central, 0)));
        assertEquals("El numero de asociado es obligatorio y solo lleva digitos", e.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220788", null, "Jaime Soto Vega", central, 0)));
    }

    /**
     * La sucursal del asociado debe estar registrada.
     */
    @Test
    public void testRegistrarSucursalInexistente() throws Exception {
        System.out.println("registrar con sucursal inexistente");
        Sucursal limon = new Sucursal("S09", "Limon");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220788", "1003", "Jaime Soto Vega", limon, 0)));
        assertEquals("La sucursal S09 no existe", e.getMessage());
    }

    /**
     * La cedula y el nombre son obligatorios.
     */
    @Test
    public void testRegistrarDatosFaltantes() throws Exception {
        System.out.println("registrar con datos faltantes");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("", "1005", "Sin Cedula", central, 1000.0)));
        assertEquals("La cedula y el nombre son obligatorios", e.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220999", "1004", " ", central, 1000.0)));
        assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220999", "1004", "Herrera, Juan", central, 1000.0)));
        assertThrows(IllegalArgumentException.class, () -> instance.registrar(null));
    }

    /**
     * El saldo de aportes inicial no puede ser negativo.
     */
    @Test
    public void testRegistrarSaldoNegativo() throws Exception {
        System.out.println("registrar con saldo negativo");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220999", "1004", "Juan Carlos Herrera", central, -1.0)));
        assertEquals("El saldo de aportes no puede ser negativo", e.getMessage());
    }

    /**
     * Test of buscarPorCedula method, of class AsociadoServicio.
     */
    @Test
    public void testBuscarPorCedula() throws Exception {
        System.out.println("buscarPorCedula");
        String cedula = "206730415";
        Asociado result = instance.buscarPorCedula(cedula);
        assertNotNull(result);
        assertEquals("Jose Luis Perez", result.getNombre());
        assertEquals(128500.0, result.getSaldoAportes(), 0.001);

        assertNull(instance.buscarPorCedula("999999999"));
    }

    /**
     * Test of buscarPorNumero method, of class AsociadoServicio.
     */
    @Test
    public void testBuscarPorNumero() throws Exception {
        System.out.println("buscarPorNumero");
        assertEquals("118450236", instance.buscarPorNumero("1001").getCedula());
        assertNull(instance.buscarPorNumero("9999"));
    }

    /**
     * Test of existe method, of class AsociadoServicio.
     */
    @Test
    public void testExiste() throws Exception {
        System.out.println("existe");
        assertTrue(instance.existe("118450236"));
        assertFalse(instance.existe("999999999"));
        assertFalse(instance.existe(""));
    }

    /**
     * Test of listarPorSucursal method, of class AsociadoServicio.
     */
    @Test
    public void testListarPorSucursal() throws Exception {
        System.out.println("listarPorSucursal");
        instance.registrar(new Asociado("301220788", "1003", "Jaime Soto Vega", central, 75000.0));
        assertEquals(2, instance.listarPorSucursal("S01").size());
        assertEquals(1, instance.listarPorSucursal("S02").size());
        assertEquals(0, instance.listarPorSucursal("S09").size());
    }

    /**
     * Test of depositarAporte method, of class AsociadoServicio: el saldo
     * nuevo queda guardado en el archivo.
     */
    @Test
    public void testDepositarAporte() throws Exception {
        System.out.println("depositarAporte");
        instance.depositarAporte("118450236", 50000.0);
        assertEquals(400000.0, instance.buscarPorCedula("118450236").getSaldoAportes(), 0.001);

        assertThrows(MontoInvalidoException.class, () -> instance.depositarAporte("118450236", 0));
        CoopeTicaException e = assertThrows(CoopeTicaException.class, () -> instance.depositarAporte("999999999", 100));
        assertEquals("No existe un asociado con la cedula 999999999", e.getMessage());
        assertEquals(400000.0, instance.buscarPorCedula("118450236").getSaldoAportes(), 0.001);
    }

    /**
     * Test of retirarAporte method, of class AsociadoServicio.
     */
    @Test
    public void testRetirarAporte() throws Exception {
        System.out.println("retirarAporte");
        instance.retirarAporte("206730415", 28500.0);
        assertEquals(100000.0, instance.buscarPorCedula("206730415").getSaldoAportes(), 0.001);

        assertThrows(SaldoInsuficienteException.class, () -> instance.retirarAporte("206730415", 100000.01));
        assertThrows(MontoInvalidoException.class, () -> instance.retirarAporte("206730415", -5));
        assertEquals(100000.0, instance.buscarPorCedula("206730415").getSaldoAportes(), 0.001);
    }

}
