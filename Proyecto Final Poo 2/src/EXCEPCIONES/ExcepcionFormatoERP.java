package EXCEPCIONES;

/**
 * Madre de las excepciones propias del ERP.
 *
 * <p>Extiende {@link IllegalArgumentException} para que los formularios que
 * ya atrapaban esa excepcion sigan funcionando sin cambios.
 *
 * @author Grupo 1
 */
public class ExcepcionFormatoERP extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /** @param mensaje texto que se muestra al usuario. */
    public ExcepcionFormatoERP(String mensaje) {
        super(mensaje);
    }
}
