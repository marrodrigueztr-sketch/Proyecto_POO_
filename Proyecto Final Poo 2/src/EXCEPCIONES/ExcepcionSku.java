package EXCEPCIONES;

/** SKU invalido: debe tener 3 letras, un guion y 4 numeros (ej. ELT-4012). */
public class ExcepcionSku extends ExcepcionFormatoERP {

    private static final long serialVersionUID = 1L;

    public ExcepcionSku(String mensaje) {
        super(mensaje);
    }
}
