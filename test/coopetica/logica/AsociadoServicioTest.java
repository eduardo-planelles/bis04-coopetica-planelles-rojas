/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.modelo.Asociado;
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
        // Se usa un archivo temporal para no tocar datos/asociados.txt
        AsociadoArchivoDAO dao = new AsociadoArchivoDAO();
        dao.nombreArchivo = carpeta.newFile("asociados.txt").getPath();
        instance = new AsociadoServicio(dao);
        instance.registrar(new Asociado("118450236", "Juana Pereira Gomez", 350000.0));
        instance.registrar(new Asociado("206730415", "Jose Luis Perez", 128500.0));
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
        Asociado a = new Asociado("301220788", "Jaime Soto Vega", 75000.0);
        String expResult = "OK";
        String result = instance.registrar(a);
        assertEquals(expResult, result);
        assertEquals(3, instance.listar().size());
    }

    /**
     * La cedula no se puede repetir.
     */
    @Test
    public void testRegistrarCedulaRepetida() throws Exception {
        System.out.println("registrar con cedula repetida");
        Asociado a = new Asociado("118450236", "Otra Persona", 1000.0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> instance.registrar(a));
        assertEquals("La cedula ya existe", e.getMessage());
        assertEquals(2, instance.listar().size());
    }

    /**
     * La cedula y el nombre son obligatorios.
     */
    @Test
    public void testRegistrarDatosFaltantes() throws Exception {
        System.out.println("registrar con datos faltantes");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("", "Sin Cedula", 1000.0)));
        assertEquals("La cedula y el nombre son obligatorios", e.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220999", " ", 1000.0)));
        assertThrows(IllegalArgumentException.class, () -> instance.registrar(null));
    }

    /**
     * El saldo de aportes inicial no puede ser negativo.
     */
    @Test
    public void testRegistrarSaldoNegativo() throws Exception {
        System.out.println("registrar con saldo negativo");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Asociado("301220999", "Juan Carlos Herrera", -1.0)));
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
     * Test of existe method, of class AsociadoServicio.
     */
    @Test
    public void testExiste() throws Exception {
        System.out.println("existe");
        assertTrue(instance.existe("118450236"));
        assertFalse(instance.existe("999999999"));
        assertFalse(instance.existe(""));
    }

}
