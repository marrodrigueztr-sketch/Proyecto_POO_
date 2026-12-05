package EXCEPCIONES;

/** Fecha invalida: debe existir en el calendario con formato DD/MM/AAAA. */
public class ExcepcionFecha extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionFecha(String mensaje) {
        super(mensaje);
    }
}
