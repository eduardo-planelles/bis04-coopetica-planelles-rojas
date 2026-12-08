/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Asociado;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
        // Se usa un archivo temporal para no tocar datos/asociados.txt
        archivo = carpeta.newFile("asociados.txt");
        instance = new AsociadoArchivoDAO();
        instance.nombreArchivo = archivo.getPath();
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
                "118450236,Juana Pereira Gomez,350000.0",
                "linea,incompleta",
                "206730415,Jose Luis Perez,128500.0"));
        List<Asociado> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("118450236", result.get(0).getCedula());
        assertEquals("Jose Luis Perez", result.get(1).getNombre());
        assertEquals(128500.0, result.get(1).getSaldoAportes(), 0.001);
    }

    /**
     * Test of agregar method, of class AsociadoArchivoDAO.
     */
    @Test
    public void testAgregar() throws Exception {
        System.out.println("agregar");
        Asociado a = new Asociado("301220788", "Jaime Soto Vega", 75000.0);
        instance.agregar(a);
        instance.agregar(new Asociado("301220999", "Juan Carlos Herrera", 1750000.0));

        List<String> lineas = Files.readAllLines(archivo.toPath());
        assertEquals(2, lineas.size());
        assertEquals("301220788,Jaime Soto Vega,75000.0", lineas.get(0));

        List<Asociado> result = instance.listar();
        assertEquals(2, result.size());
        assertEquals("Juan Carlos Herrera", result.get(1).getNombre());
        assertEquals(1750000.0, result.get(1).getSaldoAportes(), 0.001);
    }

}
