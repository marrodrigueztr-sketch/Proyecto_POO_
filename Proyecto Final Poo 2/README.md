# ERP Corporativo - Grupo 1 (POO 2026-2)

Sistema de gestión de inventarios en Java Swing (MVC) con roles, ordenamientos
propios (quicksort, mergesort, burbuja), búsqueda binaria y **persistencia en disco**.

## Cómo ejecutar

**Opción 1 - Ejecutable (recomendada):** doble click en `ERP Grupo 1.bat`
(el que está en el escritorio). Requiere el JDK de NetBeans instalado
(`C:\Program Files\Apache NetBeans\jdk`).

**Opción 2 - Desde NetBeans:** abrir el proyecto y ejecutar `VistaGUI.FrmLogin`.

**Opción 3 - Desde consola:**

```
cd "Proyecto Final Poo 2"
"C:\Program Files\Apache NetBeans\jdk\bin\java.exe" -jar dist\ERP_Grupo1.jar
```

## Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@erp.com | Admin123* |
| Gerente | gerente@erp.com | Gerente123* |
| Operario | operario@erp.com | Operario123* |

## Persistencia

- Los datos se guardan en `datos/erp_datos.ser` (se crea sola la primera vez).
- Se guarda automáticamente al cerrar el programa.
- Al arrancar, si el archivo existe se cargan esos datos; si no, se siembran
  los datos de ejemplo y se guardan.
- Para volver a los datos de ejemplo: cerrar el programa y borrar la carpeta `datos`.

## Qué hay nuevo en la entrega 3

- `PERSISTENCIA/GestorDatos`: guardar y cargar las siete entidades.
- `UTILIDADES/Validador` + paquete `EXCEPCIONES`: validaciones con regex y
  excepciones propias (correo, contraseña segura, nombre, teléfono, SKU, fecha).
- Javadoc completo en `javadoc/index.html`.
- Diagrama de clases actualizado en `UML/diagrama_clases.puml`
  (se puede pegar en <https://www.plantuml.com/plantuml> para verlo).

## Compilar desde consola

```
cd "Proyecto Final Poo 2"
dir /s /b src\*.java > fuentes.txt
"C:\Program Files\Apache NetBeans\jdk\bin\javac.exe" -encoding UTF-8 -d build_mio @fuentes.txt
"C:\Program Files\Apache NetBeans\jdk\bin\jar.exe" --create --file dist\ERP_Grupo1.jar --main-class VistaGUI.FrmLogin -C build_mio .
```
