package TEST;

import CONTROLADOR.ControladorProductos;
import CONTROLADOR.ControladorUsuario;
import CONTROLADOR.CargadorDatos;
import MODELO.Productos;
import PERSISTENCIA.GestorDatos;
import UTILIDADES.Validador;

/**
 * Prueba rapida de la persistencia y las validaciones (sin ventanas).
 * No forma parte del ERP: solo verifica que guardar y cargar funcionan.
 */
public class PruebaPersistencia {

    public static void main(String[] args) throws Exception {
        // 1. Siembra + guarda
        CargadorDatos.iniciar();
        int usuariosAntes = new ControladorUsuario().getListaUsuarios().size();
        int productosAntes = new ControladorProductos().getListaProductos().size();
        System.out.println("Antes de guardar: " + usuariosAntes + " usuarios, " + productosAntes + " productos");

        // 2. Agrega un producto nuevo y guarda
        Productos nuevo = new Productos(99, "TES-9999", "Producto de prueba", "para la prueba", 100f, 5, "Proveedor Prueba", "Electrónico", 1);
        new ControladorProductos().insertar(nuevo);
        GestorDatos.guardar();

        // 3. Limpia la memoria forzando listas vacias (simula cierre)
        ControladorProductos.setListaProductos(new java.util.ArrayList<>());
        ControladorUsuario.setListaUsuarios(new java.util.ArrayList<>());

        // 4. Carga del disco
        boolean ok = GestorDatos.cargar();
        int usuariosDespues = new ControladorUsuario().getListaUsuarios().size();
        int productosDespues = new ControladorProductos().getListaProductos().size();
        System.out.println("Carga exitosa: " + ok);
        System.out.println("Despues de cargar: " + usuariosDespues + " usuarios (esperado " + usuariosAntes
                + "), " + productosDespues + " productos (esperado " + (productosAntes + 1) + ")");

        boolean pasa = ok && usuariosDespues == usuariosAntes && productosDespues == productosAntes + 1;

        // 5. Prueba de las validaciones con regex y excepciones propias
        int fallos = 0;
        fallos += prueba(() -> Validador.validarCorreo("mal-correo"), "correo invalido");
        fallos += prueba(() -> Validador.validarCorreo("bueno@erp.com"), null);
        fallos += prueba(() -> Validador.validarContrasena("corta1*"), "contrasena corta");
        fallos += prueba(() -> Validador.validarContrasena("Buena123*"), null);
        fallos += prueba(() -> Validador.validarSku("XX-1111"), "sku invalido");
        fallos += prueba(() -> Validador.validarSku("ABC-1234"), null);
        fallos += prueba(() -> Validador.validarFecha("31/02/2026"), "fecha inexistente");
        fallos += prueba(() -> Validador.validarFecha("05/12/2026"), null);
        fallos += prueba(() -> Validador.validarTelefono("30a45"), "telefono invalido");
        fallos += prueba(() -> Validador.validarNombre("Jo"), "nombre corto");

        System.out.println("Validaciones: " + (10 - fallos) + "/10 correctas");
        System.out.println(pasa && fallos == 0 ? "TODO OK" : "FALLO ALGO");
    }

    interface Proceso { void ejecutar() throws Exception; }

    /** @return 1 si NO se comportó como se esperaba, 0 si sí. */
    static int prueba(Proceso p, String mensajeEsperado) {
        try {
            p.ejecutar();
            return mensajeEsperado == null ? 0 : 1; // no lanzo y debia lanzar
        } catch (Exception e) {
            return mensajeEsperado != null && e.getMessage() != null && e.getMessage().length() > 3 ? 0 : 1;
        }
    }
}
