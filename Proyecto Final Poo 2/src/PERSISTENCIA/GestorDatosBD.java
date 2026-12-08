package PERSISTENCIA;

import CONTROLADOR.*;
import MODELO.*;
import java.sql.*;
import java.util.ArrayList;

/**
 * Reemplaza a GestorDatos (serialización) y usa MySQL vía JDBC.
 *
 * <p>Orden de carga: paises → ciudades → usuarios → almacenes
 *                   → productos → zonas → zona_producto → movimientos.
 *
 * <p>guardar() borra las tablas dependientes y reinserta todo desde memoria.
 * Para producción se preferiría upsert por ID; para un proyecto de clase
 * este enfoque es más claro y más fácil de depurar.
 *
 * @author Grupo 1
 */
public final class GestorDatosBD {

    private GestorDatosBD() { }

    // ================================================================== //
    //  GUARDAR                                                            //
    // ================================================================== //

    /**
     * Escribe todas las listas en la base de datos.
     * Borra primero las filas existentes para evitar duplicados.
     */
    public static void guardar() {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                borrarTodo(cn);
                insertarPaises(cn);
                insertarCiudades(cn);
                insertarUsuarios(cn);
                insertarAlmacenes(cn);
                insertarProductos(cn);
                insertarZonas(cn);
                insertarMovimientos(cn);
                cn.commit();
                System.out.println("--- Datos guardados en MySQL ---");
            } catch (SQLException e) {
                cn.rollback();
                System.err.println("Error al guardar en MySQL (rollback): " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("No se pudo conectar para guardar: " + e.getMessage());
        }
    }

    // ================================================================== //
    //  CARGAR                                                             //
    // ================================================================== //

    /**
     * Lee la base de datos y llena los controladores.
     *
     * @return true si la carga fue exitosa y había datos
     */
    public static boolean cargar() {
        try (Connection cn = ConexionBD.obtener()) {
            ArrayList<Pais>               paises      = cargarPaises(cn);
            ArrayList<Ciudad>             ciudades    = cargarCiudades(cn, paises);
            ArrayList<Usuarios>           usuarios    = cargarUsuarios(cn, ciudades);
            ArrayList<Almacen>            almacenes   = cargarAlmacenes(cn, ciudades, usuarios);
            ArrayList<Productos>          productos   = cargarProductos(cn);
            ArrayList<ZonaPasillo>        zonas       = cargarZonas(cn, almacenes, productos);
            ArrayList<Movimiento_logistico> movs      = cargarMovimientos(cn, productos, usuarios);

            if (paises.isEmpty() && usuarios.isEmpty()) {
                return false;   // base vacía → sembrar datos de ejemplo
            }

            ControladorPais.setListaPaises(paises);
            ControladorCiudad.setListaCiudades(ciudades);
            ControladorUsuario.setListaUsuarios(usuarios);
            ControladorAlmacen.setListaAlmacenes(almacenes);
            ControladorProductos.setListaProductos(productos);
            ControladorZona.setListaZonas(zonas);
            ControladorMovimiento.setListaMovimientos(movs);

            System.out.println("--- Datos cargados desde MySQL ---");
            return true;
        } catch (SQLException e) {
            System.err.println("No se pudo cargar desde MySQL: " + e.getMessage());
            return false;
        }
    }

    // ================================================================== //
    //  BORRADO EN CASCADA                                                 //
    // ================================================================== //

    private static void borrarTodo(Connection cn) throws SQLException {
        // El orden importa: primero las tablas que tienen FK hacia otras
        String[] tablas = {
            "movimientos", "zona_producto", "zonas",
            "productos", "almacenes", "usuarios",
            "ciudades", "paises"
        };
        try (Statement st = cn.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : tablas) {
                st.execute("DELETE FROM " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    // ================================================================== //
    //  INSERCIONES                                                        //
    // ================================================================== //

    private static void insertarPaises(Connection cn) throws SQLException {
        String sql = "INSERT INTO paises (id, nombre) VALUES (?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Pais p : new ControladorPais().getListaPaises()) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getNombre());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertarCiudades(Connection cn) throws SQLException {
        String sql = "INSERT INTO ciudades (id, nombre, id_pais) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Ciudad c : new ControladorCiudad().getListaCiudades()) {
                ps.setInt(1, c.getId());
                ps.setString(2, c.getNombre());
                ps.setInt(3, c.getPaisReferencia().getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertarUsuarios(Connection cn) throws SQLException {
        String sql = "INSERT INTO usuarios "
                + "(id, nombre, apellido, telefono, correo, cargo, rol, contrasena, "
                + " nivel, salario, turno, id_almacen) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Usuarios u : new ControladorUsuario().getListaUsuarios()) {
                ps.setInt(1, u.getId());
                ps.setString(2, u.getNombre());
                ps.setString(3, u.getApellido());
                ps.setString(4, u.getTelefono());
                ps.setString(5, u.getCorreo());
                ps.setString(6, u.getCargo());

                if (u instanceof AdministradorSistema a) {
                    ps.setString(7, "Administrador");
                    ps.setString(8, a.getContrasena());
                    ps.setInt(9, a.getNivel());
                    ps.setNull(10, Types.FLOAT);
                    ps.setNull(11, Types.VARCHAR);
                    ps.setNull(12, Types.INTEGER);
                } else if (u instanceof GerenteGeneral g) {
                    ps.setString(7, "Gerente");
                    ps.setString(8, g.getContrasena());
                    ps.setInt(9, g.getNivel());
                    ps.setNull(10, Types.FLOAT);
                    ps.setNull(11, Types.VARCHAR);
                    ps.setNull(12, Types.INTEGER);
                } else if (u instanceof OperarioBodega o) {
                    ps.setString(7, "Operario");
                    ps.setString(8, o.getContrasena());
                    ps.setNull(9, Types.INTEGER);
                    ps.setFloat(10, o.getSalario());
                    ps.setString(11, o.getTurno());
                    int idAlmacen = (o.getAlmacenAsignado() != null) ? o.getAlmacenAsignado().getId() : 0;
                    if (idAlmacen > 0) ps.setInt(12, idAlmacen);
                    else               ps.setNull(12, Types.INTEGER);
                } else {
                    ps.setString(7, "Desconocido");
                    ps.setNull(8, Types.VARCHAR);
                    ps.setNull(9, Types.INTEGER);
                    ps.setNull(10, Types.FLOAT);
                    ps.setNull(11, Types.VARCHAR);
                    ps.setNull(12, Types.INTEGER);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertarAlmacenes(Connection cn) throws SQLException {
        String sql = "INSERT INTO almacenes (id, nombre, id_ciudad, id_gerente) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Almacen a : new ControladorAlmacen().getListaAlmacenes()) {
                ps.setInt(1, a.getId());
                ps.setString(2, a.getNombre());
                ps.setInt(3, a.getCiudad().getId());
                ps.setInt(4, a.getGerenteAsignado().getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertarProductos(Connection cn) throws SQLException {
        String sql = "INSERT INTO productos "
                + "(id, sku, nombre, descripcion, precio_unitario, stock_actual, "
                + " proveedor, tipo, id_usuario_registro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Productos p : new ControladorProductos().getListaProductos()) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getSku());
                ps.setString(3, p.getNombre());
                ps.setString(4, p.getDescripcion());
                ps.setFloat(5, p.getPreciouniitario());
                ps.setInt(6, p.getStockactual());
                ps.setString(7, p.getProveedor());
                ps.setString(8, p.getTipo());
                ps.setInt(9, p.getIdUsuarioRegistro());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertarZonas(Connection cn) throws SQLException {
        String sqlZona = "INSERT INTO zonas (id, codigo_area, capacidad_maxima, id_almacen) VALUES (?, ?, ?, ?)";
        String sqlZP   = "INSERT INTO zona_producto (id_zona, id_producto) VALUES (?, ?)";
        try (PreparedStatement psZ = cn.prepareStatement(sqlZona);
             PreparedStatement psZP = cn.prepareStatement(sqlZP)) {

            for (ZonaPasillo z : new ControladorZona().getListaZonas()) {
                psZ.setInt(1, z.getId());
                psZ.setString(2, z.getCodigoArea());
                psZ.setInt(3, z.getCapacidadMaxima());
                psZ.setInt(4, z.getAlmacenPertenece().getId());
                psZ.addBatch();

                for (Productos p : z.getListaProductos()) {
                    psZP.setInt(1, z.getId());
                    psZP.setInt(2, p.getId());
                    psZP.addBatch();
                }
            }
            psZ.executeBatch();
            psZP.executeBatch();
        }
    }

    private static void insertarMovimientos(Connection cn) throws SQLException {
        String sql = "INSERT INTO movimientos (id, fecha, tipo, cantidad, id_producto, id_operario) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (Movimiento_logistico m : new ControladorMovimiento().getListaMovimientos()) {
                ps.setInt(1, m.getId());
                ps.setString(2, m.getFecha());
                ps.setString(3, m.getTipo());
                ps.setInt(4, m.getCantidad());
                ps.setInt(5, m.getProductoInvolucrado().getId());
                ps.setInt(6, m.getOperarioResponsable().getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ================================================================== //
    //  LECTURAS                                                           //
    // ================================================================== //

    private static ArrayList<Pais> cargarPaises(Connection cn) throws SQLException {
        ArrayList<Pais> lista = new ArrayList<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nombre FROM paises")) {
            while (rs.next()) {
                lista.add(new Pais(rs.getInt("id"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    private static ArrayList<Ciudad> cargarCiudades(Connection cn, ArrayList<Pais> paises) throws SQLException {
        ArrayList<Ciudad> lista = new ArrayList<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nombre, id_pais FROM ciudades")) {
            while (rs.next()) {
                Pais p = buscarPorId(paises, rs.getInt("id_pais"));
                lista.add(new Ciudad(rs.getInt("id"), rs.getString("nombre"), p));
            }
        }
        return lista;
    }

    private static ArrayList<Usuarios> cargarUsuarios(Connection cn, ArrayList<Ciudad> ciudades) throws SQLException {
        ArrayList<Usuarios> lista = new ArrayList<>();
        // Los operarios necesitan el almacen, pero almacenes aún no están cargados.
        // Guardamos el id_almacen como campo transitorio y lo resolvemos en cargarAlmacenes.
        String sql = "SELECT id, nombre, apellido, telefono, correo, cargo, rol, "
                   + "contrasena, nivel, salario, turno, id_almacen FROM usuarios";
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String rol = rs.getString("rol");
                int id = rs.getInt("id");
                String nombre    = rs.getString("nombre");
                String apellido  = rs.getString("apellido");
                String telefono  = rs.getString("telefono");
                String correo    = rs.getString("correo");
                String cargo     = rs.getString("cargo");
                String pass      = rs.getString("contrasena");

                Usuarios u;
                switch (rol == null ? "" : rol) {
                    case "Administrador" -> {
                        AdministradorSistema a = new AdministradorSistema(
                            id, nombre, apellido, telefono, correo, cargo,
                            rs.getInt("nivel"), pass);
                        u = a;
                    }
                    case "Gerente" -> {
                        GerenteGeneral g = new GerenteGeneral(
                            id, nombre, apellido, telefono, correo, cargo,
                            rs.getInt("nivel"), pass);
                        u = g;
                    }
                    case "Operario" -> {
                        // almacen se asigna después en cargarAlmacenes
                        OperarioBodega o = new OperarioBodega(
                            id, nombre, apellido, telefono, correo, cargo,
                            rs.getFloat("salario"), rs.getString("turno"), null, pass);
                        u = o;
                    }
                    default -> {
                        AdministradorSistema a = new AdministradorSistema(
                            id, nombre, apellido, telefono, correo, cargo, 0, pass);
                        u = a;
                    }
                }
                lista.add(u);
            }
        }
        return lista;
    }

    private static ArrayList<Almacen> cargarAlmacenes(Connection cn,
            ArrayList<Ciudad> ciudades, ArrayList<Usuarios> usuarios) throws SQLException {
        ArrayList<Almacen> lista = new ArrayList<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, nombre, id_ciudad, id_gerente FROM almacenes")) {
            while (rs.next()) {
                Ciudad c = buscarPorId(ciudades, rs.getInt("id_ciudad"));
                Usuarios u = buscarUsuarioPorId(usuarios, rs.getInt("id_gerente"));
                GerenteGeneral g = (u instanceof GerenteGeneral gg) ? gg : null;
                lista.add(new Almacen(rs.getInt("id"), rs.getString("nombre"), c, g));
            }
        }
        // Resolver almacen de los operarios ahora que la lista existe
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, id_almacen FROM usuarios WHERE rol='Operario'")) {
            while (rs.next()) {
                Usuarios u = buscarUsuarioPorId(usuarios, rs.getInt("id"));
                if (u instanceof OperarioBodega op) {
                    Almacen a = buscarPorId(lista, rs.getInt("id_almacen"));
                    op.setAlmacenAsignado(a);
                }
            }
        }
        return lista;
    }

    private static ArrayList<Productos> cargarProductos(Connection cn) throws SQLException {
        ArrayList<Productos> lista = new ArrayList<>();
        String sql = "SELECT id, sku, nombre, descripcion, precio_unitario, "
                   + "stock_actual, proveedor, tipo, id_usuario_registro FROM productos";
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Productos(
                    rs.getInt("id"), rs.getString("sku"), rs.getString("nombre"),
                    rs.getString("descripcion"), rs.getFloat("precio_unitario"),
                    rs.getInt("stock_actual"), rs.getString("proveedor"),
                    rs.getString("tipo"), rs.getInt("id_usuario_registro")));
            }
        }
        return lista;
    }

    private static ArrayList<ZonaPasillo> cargarZonas(Connection cn,
            ArrayList<Almacen> almacenes, ArrayList<Productos> productos) throws SQLException {
        ArrayList<ZonaPasillo> lista = new ArrayList<>();
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, codigo_area, capacidad_maxima, id_almacen FROM zonas")) {
            while (rs.next()) {
                Almacen a = buscarPorId(almacenes, rs.getInt("id_almacen"));
                lista.add(new ZonaPasillo(
                    rs.getInt("id"), rs.getString("codigo_area"),
                    rs.getInt("capacidad_maxima"), a, new ArrayList<>()));
            }
        }
        // Cargar productos de cada zona
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_zona, id_producto FROM zona_producto")) {
            while (rs.next()) {
                ZonaPasillo z = buscarPorId(lista, rs.getInt("id_zona"));
                Productos p = buscarPorId(productos, rs.getInt("id_producto"));
                if (z != null && p != null) z.getListaProductos().add(p);
            }
        }
        return lista;
    }

    private static ArrayList<Movimiento_logistico> cargarMovimientos(Connection cn,
            ArrayList<Productos> productos, ArrayList<Usuarios> usuarios) throws SQLException {
        ArrayList<Movimiento_logistico> lista = new ArrayList<>();
        String sql = "SELECT id, fecha, tipo, cantidad, id_producto, id_operario FROM movimientos";
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Productos p = buscarPorId(productos, rs.getInt("id_producto"));
                Usuarios u = buscarUsuarioPorId(usuarios, rs.getInt("id_operario"));
                OperarioBodega op = (u instanceof OperarioBodega o) ? o : null;
                lista.add(new Movimiento_logistico(
                    rs.getInt("id"), rs.getString("fecha"), rs.getString("tipo"),
                    rs.getInt("cantidad"), p, op));
            }
        }
        return lista;
    }

    // ================================================================== //
    //  HELPERS                                                            //
    // ================================================================== //

    /** Busca en cualquier lista cuyo elemento tenga getId() == id. */
    @SuppressWarnings("unchecked")
    private static <T> T buscarPorId(ArrayList<T> lista, int id) {
        for (T item : lista) {
            try {
                int itemId = (int) item.getClass().getMethod("getId").invoke(item);
                if (itemId == id) return item;
            } catch (Exception ignored) { }
        }
        return null;
    }

    private static Usuarios buscarUsuarioPorId(ArrayList<Usuarios> lista, int id) {
        for (Usuarios u : lista) {
            if (u.getId() == id) return u;
        }
        return null;
    }
}
