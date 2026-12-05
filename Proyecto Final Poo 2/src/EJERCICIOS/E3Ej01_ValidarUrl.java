package EJERCICIOS;

import java.awt.FlowLayout;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * E3 - Ejercicio 1: Validar una URL con regex y excepcion propia.
 *
 * Patron: ^(https?:\/\/(www\.)?[a-zA-Z0-9-:]+\\.[a-zA-Z]{2,}(/.*)?$
 * Evento: MouseWheelMoved sobre el campo de texto dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej01_ValidarUrl extends JFrame {

    // --------- Excepcion propia ---------
    public static class ExcepcionUrl extends Exception {
        public ExcepcionUrl(String msg) { super(msg); }
    }

    // --------- Regex de URL ---------
    private static final String REGEX_URL =
            "^(https?:\\/\\/(www\\.)?[a-zA-Z0-9\\-]+\\.[a-zA-Z]{2,}(\\/.*)?)$";

    private final JLabel lblUrl = new JLabel("URL:");
    private final JTextField txtUrl = new JTextField(35);

    public E3Ej01_ValidarUrl() {
        super("Ejercicio E3-01 | Validar URL");
        setLayout(new FlowLayout());
        add(lblUrl);
        add(txtUrl);
        setSize(500, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Evento: rueda del raton sobre el campo -> valida
        txtUrl.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtUrl.getText().trim());
                    JOptionPane.showMessageDialog(null, "URL valida.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionUrl ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "URL invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    /**
     * Valida la URL con la expresion regular del enunciado.
     * @throws ExcepcionUrl si el formato no es valido
     */
    public static void validar(String url) throws ExcepcionUrl {
        if (url == null || !url.matches(REGEX_URL)) {
            throw new ExcepcionUrl("URL invalida. Debe empezar con http:// o https:// (ej. https://www.unal.edu.co).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej01_ValidarUrl().setVisible(true));
    }
}
