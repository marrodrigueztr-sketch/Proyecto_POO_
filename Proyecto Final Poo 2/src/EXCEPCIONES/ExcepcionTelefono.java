package EXCEPCIONES;

/** Telefono invalido: entre 7 y 15 digitos, sin letras ni simbolos. */
public class ExcepcionTelefono extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionTelefono(String mensaje) {
        super(mensaje);
    }
}
