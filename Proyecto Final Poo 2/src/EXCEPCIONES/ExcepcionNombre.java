package EXCEPCIONES;

/** Nombre o apellido invalido: minimo 3 caracteres, solo letras y espacios. */
public class ExcepcionNombre extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionNombre(String mensaje) {
        super(mensaje);
    }
}
