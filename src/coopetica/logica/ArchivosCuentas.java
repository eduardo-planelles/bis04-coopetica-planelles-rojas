/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.CuentaArchivoDAO;
import coopetica.modelo.Cuenta;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;

/**
 *
 * @author Eduardo Planelles
 */
public class ArchivosCuentas {

    private ArchivosCuentas() {
    }

    public static CuentaServicio abrir(Path ruta) throws IOException {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            throw new IOException("Seleccione un archivo de cuentas existente.");
        }
        CuentaServicio candidato = new CuentaServicio(new CuentaArchivoDAO(ruta));
        candidato.listar();
        return candidato;
    }

    public static Path conExtension(Path ruta) {
        String nombre = ruta.getFileName().toString();
        if (nombre.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            return ruta;
        }
        return ruta.resolveSibling(nombre + ".txt");
    }

    public static boolean mismoArchivo(Path origen, Path destino) throws IOException {
        if (origen == null || destino == null) {
            return false;
        }
        Path a = origen.toAbsolutePath().normalize();
        Path b = conExtension(destino).toAbsolutePath().normalize();
        if (a.equals(b)) {
            return true;
        }
        return Files.exists(a) && Files.exists(b) && Files.isSameFile(a, b);
    }

    public static void exportar(CuentaServicio servicio, Path origen, Path destino, boolean reemplazar) throws IOException {
        destino = conExtension(destino);
        if (mismoArchivo(origen, destino)) {
            throw new IOException("Elija un destino distinto del archivo activo.");
        }
        if (Files.exists(destino) && !reemplazar) {
            throw new IOException("El destino existe. Confirme antes de reemplazarlo.");
        }
        ArrayList<Cuenta> cuentas = servicio.listar();
        new CuentaArchivoDAO(destino).guardarTodas(cuentas);
    }
}
