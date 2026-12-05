package UTILIDADES;

import EXCEPCIONES.ExcepcionContrasena;
import EXCEPCIONES.ExcepcionCorreo;
import EXCEPCIONES.ExcepcionFecha;
import EXCEPCIONES.ExcepcionNombre;
import EXCEPCIONES.ExcepcionSku;
import EXCEPCIONES.ExcepcionTelefono;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Validaciones del ERP con expresiones regulares (regex) y excepciones propias.
 * Cada metodo revisa el dato y, si esta mal, lanza la excepcion de su tipo
 * con un mensaje claro para el usuario.
 *
 * @author Grupo 1
 */
public final class Validador {

    // ------------------------------------------------------------------ regex
    /** Correo: texto@dominio.ext (letras, numeros, puntos, guiones). */
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    /** Telefono: 7 a 15 digitos. */
    private static final Pattern TELEFONO = Pattern.compile("^\\d{7,15}$");

    /** Nombre: solo letras y espacios, minimo 3 caracteres en total. */
    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚÑáéíóúñ ]{3,}$");

    /** SKU: 3 letras, guion, 4 numeros (AAA-0000). */
    private static final Pattern SKU = Pattern.compile("^[A-Za-z]{3}-\\d{4}$");

    /** Fecha: DD/MM/AAAA con dia y mes de dos digitos. */
    private static final Pattern FECHA = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");

    /**
     * Contrasena segura, en cuatro revisiones:
     * minimo 8 caracteres, una mayuscula, un digito y un caracter especial.
     */
    private static final Pattern CLAVE_LARGO = Pattern.compile("^.{8,}$");
    private static final Pattern CLAVE_MAYUSCULA = Pattern.compile("[A-Z]");
    private static final Pattern CLAVE_DIGITO = Pattern.compile("\\d");
    private static final Pattern CLAVE_ESPECIAL = Pattern.compile("[^A-Za-z0-9]");

    /** Formato estricto de fechas (rechaza 31/02/2026). */
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validador() {
        // Clase de utilidades: no se instancia.
    }

    // ------------------------------------------------------------------ metodos

    /**
     * Valida un correo corporativo.
     *
     * @param correo texto a revisar
     * @return el mismo correo, ya en minusculas
     * @throws ExcepcionCorreo si el formato no es usuario@dominio.ext
     */
    public static String validarCorreo(String correo) throws ExcepcionCorreo {
        if (correo == null || !CORREO.matcher(correo).matches()) {
            throw new ExcepcionCorreo("El correo no tiene un formato valido (ej. usuario@empresa.com).");
        }
        return correo.toLowerCase();
    }

    /**
     * Valida una contrasena segura.
     *
     * @param clave contrasena a revisar
     * @return la misma contrasena si es segura
     * @throws ExcepcionContrasena si no cumple alguno de los cuatro requisitos
     */
    public static String validarContrasena(String clave) throws ExcepcionContrasena {
        if (clave == null || !CLAVE_LARGO.matcher(clave).matches()) {
            throw new ExcepcionContrasena("La contrasena debe tener al menos 8 caracteres.");
        }
        if (!CLAVE_MAYUSCULA.matcher(clave).find()) {
            throw new ExcepcionContrasena("La contrasena debe incluir al menos una letra mayuscula.");
        }
        if (!CLAVE_DIGITO.matcher(clave).find()) {
            throw new ExcepcionContrasena("La contrasena debe incluir al menos un numero.");
        }
        if (!CLAVE_ESPECIAL.matcher(clave).find()) {
            throw new ExcepcionContrasena("La contrasena debe incluir al menos un caracter especial (ej. * # !).");
        }
        return clave;
    }

    /**
     * Valida un nombre o apellido.
     *
     * @param nombre texto a revisar
     * @return el texto recortado
     * @throws ExcepcionNombre si tiene menos de 3 letras, numeros o simbolos
     */
    public static String validarNombre(String nombre) throws ExcepcionNombre {
        if (nombre == null) {
            throw new ExcepcionNombre("El nombre es obligatorio.");
        }
        String t = nombre.trim();
        if (t.length() < 3 || !NOMBRE.matcher(t).matches()) {
            throw new ExcepcionNombre("El nombre debe tener al menos 3 caracteres y solo letras y espacios.");
        }
        return t;
    }

    /**
     * Valida un telefono.
     *
     * @param telefono texto a revisar
     * @return el mismo telefono
     * @throws ExcepcionTelefono si tiene letras, simbolos o longitud incorrecta
     */
    public static String validarTelefono(String telefono) throws ExcepcionTelefono {
        if (telefono == null || !TELEFONO.matcher(telefono).matches()) {
            throw new ExcepcionTelefono("El telefono debe tener entre 7 y 15 digitos, sin letras ni simbolos.");
        }
        return telefono;
    }

    /**
     * Valida un SKU de producto.
     *
     * @param sku texto a revisar (se convierte a mayusculas)
     * @return el SKU normalizado
     * @throws ExcepcionSku si no cumple el formato AAA-0000
     */
    public static String validarSku(String sku) throws ExcepcionSku {
        String s = sku == null ? "" : sku.trim().toUpperCase();
        if (!SKU.matcher(s).matches()) {
            throw new ExcepcionSku("El SKU debe tener 3 letras, un guion y 4 numeros (ej. ELT-4012).");
        }
        return s;
    }

    /**
     * Valida una fecha y la convierte a {@link LocalDate}.
     *
     * @param fecha texto con la fecha
     * @return la fecha como objeto, o null si el texto viene vacio
     * @throws ExcepcionFecha si el formato no es DD/MM/AAAA o el dia no existe
     */
    public static LocalDate validarFecha(String fecha) throws ExcepcionFecha {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        String t = fecha.trim();
        if (!FECHA.matcher(t).matches()) {
            throw new ExcepcionFecha("La fecha debe tener el formato DD/MM/AAAA.");
        }
        try {
            return LocalDate.parse(t, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new ExcepcionFecha("La fecha no existe en el calendario (revise dia y mes).");
        }
    }
}
