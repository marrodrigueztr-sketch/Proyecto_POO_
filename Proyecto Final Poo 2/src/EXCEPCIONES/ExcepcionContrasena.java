package EXCEPCIONES;

/** Contrasena que no cumple la politica: 8+ caracteres, mayuscula, digito y caracter especial. */
public class ExcepcionContrasena extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionContrasena(String mensaje) {
        super(mensaje);
    }
}
