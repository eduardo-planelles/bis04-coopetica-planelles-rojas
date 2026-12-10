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
 * Abre y exporta los archivos de cuentas que escoge el usuario.
 *
 * @author Eduardo Planelles
 */
public class ArchivosCuentas {

    /**
     * Constructor privado: la clase solo tiene metodos estaticos.
     */
    private ArchivosCuentas() {
    }

    /**
     * Abre un archivo de cuentas y lo lee una vez para revisar que sirve.
     *
     * @param ruta archivo de cuentas
     * @return el servicio de cuentas que trabaja sobre ese archivo
     * @throws IOException si el archivo no existe o no se puede leer
     */
    public static CuentaServicio abrir(Path ruta) throws IOException {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            throw new IOException("Seleccione un archivo de cuentas existente.");
        }
        CuentaServicio candidato = new CuentaServicio(new CuentaArchivoDAO(ruta));
        candidato.listar();
        return candidato;
    }

    /**
     * Agrega la extension .txt al nombre del archivo si no la tiene.
     *
     * @param ruta ruta del archivo
     * @return la ruta con la extension .txt
     */
    public static Path conExtension(Path ruta) {
        String nombre = ruta.getFileName().toString();
        if (nombre.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            return ruta;
        }
        return ruta.resolveSibling(nombre + ".txt");
    }

    /**
     * Revisa si el origen y el destino (con .txt) son el mismo archivo.
     *
     * @param origen archivo activo
     * @param destino archivo de destino
     * @return true si son el mismo archivo; false si alguno es null
     * @throws IOException si no se pueden comparar los archivos
     */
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

    /**
     * Copia todas las cuentas del servicio a otro archivo. No deja escribir
     * sobre el archivo activo ni reemplazar un destino sin confirmacion.
     *
     * @param servicio servicio con las cuentas a exportar
     * @param origen archivo activo
     * @param destino archivo de destino; se le agrega .txt si no lo tiene
     * @param reemplazar true si el usuario confirmo reemplazar el destino
     * @throws IOException si el destino no sirve o no se puede escribir
     */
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
