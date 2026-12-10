/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.ParametrosArchivoDAO;
import coopetica.modelo.InteresCompuesto;
import coopetica.modelo.InteresSimple;
import coopetica.modelo.Parametro;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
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
public class ParametroServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo;
    private ParametroServicio instance;

    public ParametroServicioTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        archivo = new File(carpeta.getRoot(), "parametros.txt");
        instance = new ParametroServicio(new ParametrosArchivoDAO(archivo.getPath()));
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Sin parametros guardados se usan los valores iniciales.
     */
    @Test
    public void testListarValoresIniciales() throws Exception {
        System.out.println("listar valores iniciales");
        assertEquals(4, instance.listar().size());
        assertEquals(Arrays.asList(ParametroServicio.LIMITE_SOBREGIRO_INICIAL),
                instance.listarValores(Parametro.LIMITE_SOBREGIRO));
        assertEquals(Arrays.asList(ParametroServicio.TASA_INICIAL), instance.listarTasas(new InteresSimple()));
        assertEquals(Arrays.asList(ParametroServicio.TASA_INICIAL), instance.listarTasas(new InteresCompuesto()));
        assertEquals(Arrays.asList(ParametroServicio.TASA_AHORRO_INICIAL), instance.listarValores(Parametro.TASA_AHORRO));
    }

    /**
     * Test of agregar method, of class ParametroServicio.
     */
    @Test
    public void testAgregar() throws Exception {
        System.out.println("agregar");
        assertEquals("OK", instance.agregar(new Parametro(Parametro.LIMITE_SOBREGIRO, 20000.0)));
        assertEquals("OK", instance.agregar(new Parametro(Parametro.LIMITE_SOBREGIRO, 50000.0)));
        assertEquals("OK", instance.agregar(new Parametro(Parametro.TASA_COMPUESTO, 0.10)));
        assertEquals(Arrays.asList("LIMITE_SOBREGIRO,100000.0,SI", "TASA_SIMPLE,0.12,SI", "TASA_COMPUESTO,0.12,SI",
                "TASA_AHORRO,0.03,SI", "LIMITE_SOBREGIRO,20000.0,SI", "LIMITE_SOBREGIRO,50000.0,SI", "TASA_COMPUESTO,0.1,SI"),
                Files.readAllLines(archivo.toPath()));

        assertEquals(Arrays.asList(20000.0, 50000.0, 100000.0), instance.listarValores(Parametro.LIMITE_SOBREGIRO));
        assertEquals(Arrays.asList(0.10, 0.12), instance.listarTasas(new InteresCompuesto()));
        assertEquals(Arrays.asList(0.12), instance.listarTasas(new InteresSimple()));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.agregar(new Parametro(Parametro.LIMITE_SOBREGIRO, 50000.0)));
        assertEquals("Ya existe ese valor en Limite de sobregiro (cuenta corriente)."
                + " Seleccionelo en la tabla para modificarlo.", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> instance.agregar(null));
        assertEquals(7, instance.listar().size());
    }

    /**
     * Test of modificar method, of class ParametroServicio.
     */
    @Test
    public void testModificar() throws Exception {
        System.out.println("modificar");
        Parametro original = new Parametro(Parametro.TASA_SIMPLE, 0.12);
        instance.agregar(new Parametro(Parametro.TASA_SIMPLE, 0.15));

        assertEquals("OK", instance.modificar(original, new Parametro(Parametro.TASA_SIMPLE, 0.12, false)));
        assertEquals(Arrays.asList(0.15), instance.listarTasas(new InteresSimple()));
        assertEquals("TASA_SIMPLE,0.12,NO", Files.readAllLines(archivo.toPath()).get(1));

        assertEquals("OK", instance.modificar(new Parametro(Parametro.TASA_SIMPLE, 0.15),
                new Parametro(Parametro.TASA_SIMPLE, 0.18)));
        assertEquals(Arrays.asList(0.18), instance.listarTasas(new InteresSimple()));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.modificar(new Parametro(Parametro.TASA_SIMPLE, 0.18),
                        new Parametro(Parametro.TASA_SIMPLE, 0.18, false)));
        assertEquals("Debe quedar al menos un valor activo en Tasa anual interes simple (prestamos).", e.getMessage());
        e = assertThrows(IllegalArgumentException.class,
                () -> instance.modificar(new Parametro(Parametro.TASA_SIMPLE, 0.18),
                        new Parametro(Parametro.TASA_SIMPLE, 0.12)));
        assertEquals("Ya existe ese valor en Tasa anual interes simple (prestamos).", e.getMessage());
        e = assertThrows(IllegalArgumentException.class,
                () -> instance.modificar(new Parametro(Parametro.LIMITE_SOBREGIRO, 1.0),
                        new Parametro(Parametro.LIMITE_SOBREGIRO, 2.0)));
        assertEquals("No existe ese valor en Limite de sobregiro (cuenta corriente).", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> instance.modificar(original,
                new Parametro(Parametro.TASA_COMPUESTO, 0.12)));
        assertEquals(Arrays.asList(0.18), instance.listarTasas(new InteresSimple()));
    }

    /**
     * Siempre debe quedar al menos un valor activo de cada parametro.
     */
    @Test
    public void testSiempreHayUnoActivo() throws Exception {
        System.out.println("siempreHayUnoActivo");
        Files.write(archivo.toPath(), Arrays.asList("TASA_SIMPLE,0.15,NO", "TASA_SIMPLE,0.12,NO"));
        assertEquals(Arrays.asList(100000.0), instance.listarValores(Parametro.LIMITE_SOBREGIRO));
        assertEquals(Arrays.asList(0.12), instance.listarTasas(new InteresSimple()));
        assertEquals(5, instance.listar().size());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> instance.modificar(new Parametro(Parametro.LIMITE_SOBREGIRO, 100000.0),
                        new Parametro(Parametro.LIMITE_SOBREGIRO, 100000.0, false)));
        assertEquals("Debe quedar al menos un valor activo en Limite de sobregiro (cuenta corriente).", e.getMessage());
        assertEquals("OK", instance.agregar(new Parametro(Parametro.LIMITE_SOBREGIRO, 20000.0, false)));
        assertEquals(Arrays.asList(100000.0), instance.listarValores(Parametro.LIMITE_SOBREGIRO));
    }

    /**
     * Un archivo con un parametro desconocido o con un valor negativo no se
     * acepta.
     */
    @Test
    public void testArchivoInvalido() throws Exception {
        System.out.println("archivo invalido");
        Files.write(archivo.toPath(), Arrays.asList("LIMITE_SOBREGIRO,100000.0,SI", "OTRO,1,SI"));
        assertThrows(IOException.class, () -> instance.listar());

        Files.write(archivo.toPath(), Arrays.asList("LIMITE_SOBREGIRO,-1,SI"));
        assertThrows(IOException.class, () -> instance.listar());

        Files.write(archivo.toPath(), Arrays.asList("TASA_SIMPLE,0.12,TALVEZ"));
        assertThrows(IOException.class, () -> instance.listar());

        Files.write(archivo.toPath(), Arrays.asList("TASA_SIMPLE,doce,SI"));
        assertThrows(IOException.class, () -> instance.listar());
    }

}
