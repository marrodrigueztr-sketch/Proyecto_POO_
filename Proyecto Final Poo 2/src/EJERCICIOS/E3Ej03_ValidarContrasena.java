package EJERCICIOS;

import java.awt.FlowLayout;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * E3 - Ejercicio 3: Validar contrasena segura con regex y excepcion propia.
 *
 * Reglas: minimo 8 caracteres, una mayuscula, un digito y un caracter especial.
 * Evento: MouseWheelMoved sobre el campo de contrasena dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej03_ValidarContrasena extends JFrame {

    public static class ExcepcionContrasenaSegura extends Exception {
        public ExcepcionContrasenaSegura(String msg) { super(msg); }
    }

    private static final String REGEX_LARGO    = "^.{8,}$";
    private static final String REGEX_MAYUSCULA = ".*[A-Z].*";
    private static final String REGEX_DIGITO    = ".*\\d.*";
    private static final String REGEX_ESPECIAL  = ".*[^A-Za-z0-9].*";

    private final JLabel         lblClave = new JLabel("Contrasena:");
    private final JPasswordField txtClave = new JPasswordField(25);

    public E3Ej03_ValidarContrasena() {
        super("Ejercicio E3-03 | Validar Contrasena");
        setLayout(new FlowLayout());
        add(lblClave);
        add(txtClave);
        setSize(420, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtClave.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(new String(txtClave.getPassword()));
                    JOptionPane.showMessageDialog(null, "Contrasena segura.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionContrasenaSegura ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Contrasena debil",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String clave) throws ExcepcionContrasenaSegura {
        if (clave == null || clave.isEmpty())
            throw new ExcepcionContrasenaSegura("La contrasena es obligatoria.");
        if (!clave.matches(REGEX_LARGO))
            throw new ExcepcionContrasenaSegura("La contrasena debe tener al menos 8 caracteres.");
        if (!clave.matches(REGEX_MAYUSCULA))
            throw new ExcepcionContrasenaSegura("Debe incluir al menos una letra mayuscula.");
        if (!clave.matches(REGEX_DIGITO))
            throw new ExcepcionContrasenaSegura("Debe incluir al menos un numero.");
        if (!clave.matches(REGEX_ESPECIAL))
            throw new ExcepcionContrasenaSegura("Debe incluir al menos un caracter especial (ej. * # !).");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej03_ValidarContrasena().setVisible(true));
    }
}
