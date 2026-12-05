package PERSISTENCIA;

import CONTROLADOR.ControladorAlmacen;
import CONTROLADOR.ControladorCiudad;
import CONTROLADOR.ControladorMovimiento;
import CONTROLADOR.ControladorPais;
import CONTROLADOR.ControladorProductos;
import CONTROLADOR.ControladorUsuario;
import CONTROLADOR.ControladorZona;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Guarda y carga toda la informacion del ERP en un archivo binario
 * (serializacion de objetos de Java). asi los datos sobreviven al cierre.
 *
 * <p>Orden fijo en que se escriben y leen las listas:
 * paises, ciudades, usuarios, almacenes, productos, zonas, movimientos.
 * Las referencias entre objetos (una finca con su ciudad) se conservan
 * porque Java serializa el grafo completo.
 *
 * @author Grupo 1
 */
public final class GestorDatos {

    /** Archivo donde vive la copia de los datos. */
    private static final File ARCHIVO = new File("datos", "erp_datos.ser");

    private GestorDatos() {
        // Clase de utilidades: no se instancia.
    }

    /** @return true si ya existe una copia guardada en disco. */
    public static boolean existeCopia() {
        return ARCHIVO.exists();
    }

    /**
     * Escribe las siete listas del sistema en el archivo.
     * Si algo falla, el programa sigue en memoria y muestra el error en consola.
     */
    public static void guardar() {
        try {
            if (ARCHIVO.getParentFile() != null) {
                ARCHIVO.getParentFile().mkdirs();
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
                out.writeObject(new ControladorPais().getListaPaises());
                out.writeObject(new ControladorCiudad().getListaCiudades());
                out.writeObject(new ControladorUsuario().getListaUsuarios());
                out.writeObject(new ControladorAlmacen().getListaAlmacenes());
                out.writeObject(new ControladorProductos().getListaProductos());
                out.writeObject(new ControladorZona().getListaZonas());
                out.writeObject(new ControladorMovimiento().getListaMovimientos());
            }
        } catch (IOException e) {
            System.err.println("No se pudo guardar la informacion: " + e.getMessage());
        }
    }

    /**
     * Lee las siete listas del archivo y las instala en los controladores.
     *
     * @return true si la carga fue exitosa, false si no hay archivo o esta dañado
     */
    @SuppressWarnings("unchecked")
    public static boolean cargar() {
        if (!ARCHIVO.exists()) {
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARCHIVO))) {
            ControladorPais.setListaPaises((ArrayList<MODELO.Pais>) in.readObject());
            ControladorCiudad.setListaCiudades((ArrayList<MODELO.Ciudad>) in.readObject());
            ControladorUsuario.setListaUsuarios((ArrayList<MODELO.Usuarios>) in.readObject());
            ControladorAlmacen.setListaAlmacenes((ArrayList<MODELO.Almacen>) in.readObject());
            ControladorProductos.setListaProductos((ArrayList<MODELO.Productos>) in.readObject());
            ControladorZona.setListaZonas((ArrayList<MODELO.ZonaPasillo>) in.readObject());
            ControladorMovimiento.setListaMovimientos((ArrayList<MODELO.Movimiento_logistico>) in.readObject());
            return true;
        } catch (Exception e) {
            System.err.println("No se pudo cargar la informacion: " + e.getMessage());
            return false;
        }
    }

    /** Borra la copia guardada (el sistema volveria a sembrar datos de ejemplo). */
    public static void borrarCopia() {
        if (ARCHIVO.exists() && !ARCHIVO.delete()) {
            System.err.println("No se pudo borrar " + ARCHIVO.getAbsolutePath());
        }
    }
}
