# Guía: Migrar la persistencia de archivos a base de datos MySQL

## Qué hay ahora

El sistema guarda los datos en `datos/erp_datos.ser` usando serialización de Java
(clase `PERSISTENCIA/GestorDatos`). Todo vive en memoria y se escribe en un solo
archivo binario al cerrar el programa.

---

## 1. Instalar y crear la base de datos

1. Descargar e instalar **MySQL Community Server** desde https://dev.mysql.com/downloads/
2. Abrir MySQL Workbench o la consola de MySQL y ejecutar:

```sql
CREATE DATABASE erp_grupo1 CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE erp_grupo1;
```

---

## 2. Crear las tablas

Pegar este script en MySQL y ejecutarlo:

```sql
CREATE TABLE paises (
    id    INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

CREATE TABLE ciudades (
    id        INT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    id_pais   INT NOT NULL,
    FOREIGN KEY (id_pais) REFERENCES paises(id)
);

CREATE TABLE usuarios (
    id        INT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    apellido  VARCHAR(100),
    telefono  VARCHAR(20),
    correo    VARCHAR(150) NOT NULL UNIQUE,
    cargo     VARCHAR(100),
    rol       VARCHAR(30) NOT NULL,   -- 'Administrador', 'GerenteGeneral', 'OperarioBodega'
    contrasena VARCHAR(255) NOT NULL,
    nivel     INT,                    -- para Admin y Gerente
    salario   DECIMAL(12,2),          -- para Operario
    turno     VARCHAR(20),            -- para Operario
    id_almacen_asignado INT           -- para Operario (FK añadida luego)
);

CREATE TABLE almacenes (
    id              INT PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    id_ciudad       INT NOT NULL,
    id_gerente      INT,
    FOREIGN KEY (id_ciudad)  REFERENCES ciudades(id),
    FOREIGN KEY (id_gerente) REFERENCES usuarios(id)
);

ALTER TABLE usuarios
    ADD CONSTRAINT fk_operario_almacen
    FOREIGN KEY (id_almacen_asignado) REFERENCES almacenes(id);

CREATE TABLE productos (
    id                 INT PRIMARY KEY,
    sku                VARCHAR(10) NOT NULL UNIQUE,
    nombre             VARCHAR(150) NOT NULL,
    descripcion        TEXT,
    precio_unitario    DECIMAL(12,2) NOT NULL,
    stock_actual       INT NOT NULL DEFAULT 0,
    proveedor          VARCHAR(150),
    tipo               VARCHAR(50),
    id_usuario_registro INT
);

CREATE TABLE zonas_pasillos (
    id                INT PRIMARY KEY,
    codigo_area       VARCHAR(20) NOT NULL,
    capacidad_maxima  INT NOT NULL,
    id_almacen        INT NOT NULL,
    FOREIGN KEY (id_almacen) REFERENCES almacenes(id)
);

CREATE TABLE zona_productos (
    id_zona     INT NOT NULL,
    id_producto INT NOT NULL,
    PRIMARY KEY (id_zona, id_producto),
    FOREIGN KEY (id_zona)     REFERENCES zonas_pasillos(id),
    FOREIGN KEY (id_producto) REFERENCES productos(id)
);

CREATE TABLE movimientos (
    id            INT PRIMARY KEY,
    fecha         VARCHAR(10) NOT NULL,
    tipo          VARCHAR(20) NOT NULL,
    cantidad      INT NOT NULL,
    id_producto   INT,
    id_operario   INT,
    FOREIGN KEY (id_producto) REFERENCES productos(id),
    FOREIGN KEY (id_operario) REFERENCES usuarios(id)
);
```

---

## 3. Agregar el conector JDBC al proyecto

1. Descargar **MySQL Connector/J** (archivo `.jar`) desde https://dev.mysql.com/downloads/connector/j/
2. En NetBeans: clic derecho en el proyecto → **Properties** → **Libraries** → **Add JAR/Folder** → seleccionar el `.jar` descargado.

---

## 4. Crear la clase de conexión

Crear el archivo `PERSISTENCIA/ConexionBD.java`:

```java
package PERSISTENCIA;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre y cierra la conexion con MySQL.
 * Cambiar URL, USUARIO y CLAVE segun el entorno.
 */
public final class ConexionBD {

    private static final String URL    = "jdbc:mysql://localhost:3306/erp_grupo1?useSSL=false&serverTimezone=America/Bogota";
    private static final String USUARIO = "root";
    private static final String CLAVE   = "tu_contrasena_aqui";

    private ConexionBD() {}

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
```

> **Importante:** no guardar la contraseña en el código en producción. Usarla solo para pruebas.

---

## 5. Reemplazar GestorDatos

Crear `PERSISTENCIA/GestorDatosBD.java` que implemente los mismos métodos `guardar()` y `cargar()` pero usando SQL en lugar de serialización. Esquema básico de cada método:

### `guardar()`

```java
public static void guardar() {
    try (Connection con = ConexionBD.abrir()) {
        guardarPaises(con);
        guardarCiudades(con);
        guardarUsuarios(con);
        guardarAlmacenes(con);
        guardarProductos(con);
        guardarZonas(con);
        guardarMovimientos(con);
    } catch (SQLException e) {
        System.err.println("Error al guardar en BD: " + e.getMessage());
    }
}
```

Cada método usa `INSERT INTO ... ON DUPLICATE KEY UPDATE ...` para no duplicar datos.

Ejemplo para países:

```java
private static void guardarPaises(Connection con) throws SQLException {
    String sql = "INSERT INTO paises (id, nombre) VALUES (?, ?) ON DUPLICATE KEY UPDATE nombre = VALUES(nombre)";
    try (PreparedStatement ps = con.prepareStatement(sql)) {
        for (MODELO.Pais p : new CONTROLADOR.ControladorPais().getListaPaises()) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.executeUpdate();
        }
    }
}
```

Repetir el mismo patrón para ciudades, usuarios, almacenes, productos, zonas y movimientos.

### `cargar()`

```java
public static boolean cargar() {
    try (Connection con = ConexionBD.abrir()) {
        List<Pais> paises = cargarPaises(con);
        // ... cargar el resto en orden
        ControladorPais.setListaPaises(new ArrayList<>(paises));
        // ... instalar el resto en los controladores
        return true;
    } catch (SQLException e) {
        System.err.println("Error al cargar desde BD: " + e.getMessage());
        return false;
    }
}
```

Ejemplo para países:

```java
private static List<Pais> cargarPaises(Connection con) throws SQLException {
    List<Pais> lista = new ArrayList<>();
    try (Statement st = con.createStatement();
         ResultSet rs = st.executeQuery("SELECT id, nombre FROM paises ORDER BY id")) {
        while (rs.next()) {
            lista.add(new Pais(rs.getInt("id"), rs.getString("nombre")));
        }
    }
    return lista;
}
```

---

## 6. Actualizar CargadorDatos

En `CargadorDatos.java`, cambiar la línea que llama a `GestorDatos` por `GestorDatosBD`:

```java
public static void iniciar() {
    if (GestorDatosBD.cargar()) {
        System.out.println("Datos cargados desde MySQL.");
    } else {
        cargarTodo();
        GestorDatosBD.guardar();
        System.out.println("Datos de ejemplo sembrados en MySQL.");
    }
}
```

Y en `FrmLogin.main()`:

```java
Runtime.getRuntime().addShutdownHook(new Thread(GestorDatosBD::guardar));
```

---

## 7. Orden de carga (importante)

Las tablas tienen llaves foráneas, así que cargar en este orden evita errores:

1. Países
2. Ciudades (necesita países)
3. Usuarios sin almacén todavía
4. Almacenes (necesita ciudades y gerentes)
5. Actualizar `id_almacen_asignado` de los operarios
6. Productos
7. Zonas (necesita almacenes)
8. Tabla `zona_productos` (necesita zonas y productos)
9. Movimientos (necesita productos y operarios)

---

## 8. Verificar que funciona

Después de hacer los cambios:

1. Correr el programa una vez: los datos de ejemplo deben aparecer en MySQL.
2. Verificar con: `SELECT * FROM usuarios;` en MySQL Workbench.
3. Crear un usuario nuevo en el programa, cerrarlo y volver a abrirlo: el usuario debe seguir.
4. Compilar y empaquetar el `.jar` de nuevo.

---

## Resumen de archivos a crear o cambiar

| Archivo | Acción |
|---|---|
| `PERSISTENCIA/ConexionBD.java` | Crear nuevo |
| `PERSISTENCIA/GestorDatosBD.java` | Crear nuevo (reemplaza GestorDatos) |
| `CONTROLADOR/CargadorDatos.java` | Cambiar `GestorDatos` por `GestorDatosBD` |
| `VistaGUI/FrmLogin.java` | Cambiar el shutdown hook |
| `MODELO/*.java` | No cambian (ya tienen `Serializable`, que no afecta a JDBC) |
