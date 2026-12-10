/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.SucursalArchivoDAO;
import coopetica.modelo.Sucursal;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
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
public class SucursalServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo;
    private SucursalServicio instance;

    public SucursalServicioTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        archivo = new File(carpeta.getRoot(), "sucursales.txt");
        instance = new SucursalServicio(new SucursalArchivoDAO(archivo.getPath()));
        instance.registrar(new Sucursal("S01", "San Jose Central"));
        instance.registrar(new Sucursal("S02", "Heredia"));
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of listar method, of class SucursalServicio.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        ArrayList<Sucursal> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("S01", result.get(0).getCodigo());
        assertEquals("Heredia", result.get(1).getNombre());
    }

    /**
     * Test of registrar method, of class SucursalServicio.
     */
    @Test
    public void testRegistrar() throws Exception {
        System.out.println("registrar");
        assertEquals("OK", instance.registrar(new Sucursal("S03", "Cartago")));
        assertEquals(3, instance.listar().size());

        List<String> lineas = Files.readAllLines(archivo.toPath());
        assertEquals("S03,Cartago,SI", lineas.get(2));

        assertEquals("OK", instance.registrar(new Sucursal("S04", "Limon", false)));
        assertEquals("S04,Limon,NO", Files.readAllLines(archivo.toPath()).get(3));
        assertFalse(instance.buscar("S04").isActivo());
    }

    /**
     * Test of modificar method, of class SucursalServicio.
     */
    @Test
    public void testModificar() throws Exception {
        System.out.println("modificar");
        assertEquals("OK", instance.modificar(new Sucursal("S02", "Heredia Centro", false)));
        Sucursal result = instance.buscar("S02");
        assertEquals("Heredia Centro", result.getNombre());
        assertFalse(result.isActivo());
        assertEquals("S02,Heredia Centro,NO", Files.readAllLines(archivo.toPath()).get(1));
        assertEquals(2, instance.listar().size());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.modificar(new Sucursal("S09", "No existe")));
        assertEquals("No existe una sucursal con el codigo S09", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> instance.modificar(null));
    }

    /**
     * Un archivo con el formato anterior (sin el campo activo) se lee con las
     * sucursales activas; un valor distinto de SI o NO es un archivo invalido.
     */
    @Test
    public void testArchivoActivo() throws Exception {
        System.out.println("archivo con el campo activo");
        Files.write(archivo.toPath(), Arrays.asList("S01,San Jose Central", "S02,Heredia,NO"));
        ArrayList<Sucursal> result = instance.listar();
        assertTrue(result.get(0).isActivo());
        assertFalse(result.get(1).isActivo());

        Files.write(archivo.toPath(), Arrays.asList("S01,San Jose Central,TALVEZ"));
        assertThrows(IOException.class, () -> instance.listar());
    }

    /**
     * No se registran dos sucursales con el mismo codigo.
     */
    @Test
    public void testRegistrarCodigoRepetido() throws Exception {
        System.out.println("registrar codigo repetido");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.registrar(new Sucursal("S01", "Otra")));
        assertEquals("Ya existe una sucursal con el codigo S01", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> instance.registrar(null));
        assertEquals(2, instance.listar().size());
    }

    /**
     * Test of buscar method, of class SucursalServicio.
     */
    @Test
    public void testBuscar() throws Exception {
        System.out.println("buscar");
        assertEquals("Heredia", instance.buscar("S02").getNombre());
        assertEquals("Heredia", instance.buscar("s02").getNombre());
        assertNull(instance.buscar("S99"));
    }

}
