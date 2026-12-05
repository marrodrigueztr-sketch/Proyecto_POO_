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
 * E3 - Ejercicio 10: Validar direccion IPv4 con regex y excepcion propia.
 *
 * Formato: cuatro grupos de 0-255 separados por puntos (ej. 192.168.1.1).
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej10_ValidarIp extends JFrame {

    public static class ExcepcionIpInvalida extends Exception {
        public ExcepcionIpInvalida(String msg) { super(msg); }
    }

    // Cada octeto: 0-9, 10-99, 100-199, 200-249, 250-255
    private static final String OCTETO =
            "(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]\\d|\\d)";
    private static final String REGEX_IP =
            "^" + OCTETO + "\\." + OCTETO + "\\." + OCTETO + "\\." + OCTETO + "$";

    private final JLabel     lblIp = new JLabel("Direccion IP:");
    private final JTextField txtIp = new JTextField(18);

    public E3Ej10_ValidarIp() {
        super("Ejercicio E3-10 | Validar IP");
        setLayout(new FlowLayout());
        add(lblIp);
        add(txtIp);
        setSize(380, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtIp.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtIp.getText().trim());
                    JOptionPane.showMessageDialog(null, "Direccion IP valida.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionIpInvalida ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "IP invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String ip) throws ExcepcionIpInvalida {
        if (ip == null || !ip.matches(REGEX_IP)) {
            throw new ExcepcionIpInvalida(
                    "IP invalida. Formato: cuatro grupos de 0-255 separados por puntos (ej. 192.168.1.1).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej10_ValidarIp().setVisible(true));
    }
}
