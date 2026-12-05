package EXCEPCIONES;

/** Correo con formato invalido (debe ser usuario@dominio.ext). */
public class ExcepcionCorreo extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionCorreo(String mensaje) {
        super(mensaje);
    }
}
