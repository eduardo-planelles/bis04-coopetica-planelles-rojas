/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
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
public class AsociadoArchivoDAOTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo;
    private Sucursal central;
    private AsociadoArchivoDAO instance;

    public AsociadoArchivoDAOTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        SucursalArchivoDAO sucursales = new SucursalArchivoDAO(new File(carpeta.getRoot(), "sucursales.txt").getPath());
        central = new Sucursal("S01", "San Jose Central");
        ArrayList<Sucursal> lista = new ArrayList<>();
        lista.add(central);
        lista.add(new Sucursal("S02", "Heredia"));
        sucursales.guardarTodas(lista);

        archivo = new File(carpeta.getRoot(), "asociados.txt");
        instance = new AsociadoArchivoDAO(archivo.getPath(), sucursales);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of listar method, of class AsociadoArchivoDAO.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        assertEquals(0, instance.listar().size());

        Files.write(archivo.toPath(), List.of(
                "118450236,1001,Juana Pereira Gomez,S01,350000.0",
                "",
                "206730415,1002,Jose Luis Perez,S02,128500.0"));
        List<Asociado> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("118450236", result.get(0).getCedula());
        assertEquals("1001", result.get(0).getNumeroAsociado());
        assertEquals(central, result.get(0).getSucursal());
        assertEquals("Heredia", result.get(1).getSucursal().getNombre());
        assertEquals(128500.0, result.get(1).getSaldoAportes(), 0.001);
    }

    /**
     * Una linea incompleta o con una sucursal que no existe detiene la
     * lectura.
     */
    @Test
    public void testListarLineaInvalida() throws Exception {
        System.out.println("listar con linea invalida");
        Files.write(archivo.toPath(), List.of("linea,incompleta"));
        assertThrows(IOException.class, () -> instance.listar());

        Files.write(archivo.toPath(), List.of("118450236,1001,Juana Pereira Gomez,S99,350000.0"));
        IOException e = assertThrows(IOException.class, () -> instance.listar());
        assertTrue(e.getMessage().contains("Sucursal S99 no existe"));
    }

    /**
     * Test of agregar method, of class AsociadoArchivoDAO.
     */
    @Test
    public void testAgregar() throws Exception {
        System.out.println("agregar");
        Asociado a = new Asociado("301220788", "1003", "Jaime Soto Vega", central, 75000.0);
        instance.agregar(a);
        instance.agregar(new Asociado("301220999", "1004", "Juan Carlos Herrera", new Sucursal("S02", "Heredia"), 1750000.0));

        List<String> lineas = Files.readAllLines(archivo.toPath());
        assertEquals(2, lineas.size());
        assertEquals("301220788,1003,Jaime Soto Vega,S01,75000.0", lineas.get(0));

        List<Asociado> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("Juan Carlos Herrera", result.get(1).getNombre());
        assertEquals(1750000.0, result.get(1).getSaldoAportes(), 0.001);
    }

    /**
     * Test of guardarTodos method, of class AsociadoArchivoDAO.
     */
    @Test
    public void testGuardarTodos() throws Exception {
        System.out.println("guardarTodos");
        instance.agregar(new Asociado("301220788", "1003", "Jaime Soto Vega", central, 75000.0));
        List<Asociado> lista = instance.listar();
        lista.get(0).depositarAporte(25000.0);
        instance.guardarTodos(lista);

        assertEquals(1, instance.listar().size());
        assertEquals(100000.0, instance.listar().get(0).getSaldoAportes(), 0.001);
    }

}
