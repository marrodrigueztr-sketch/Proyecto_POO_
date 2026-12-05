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
 * E3 - Ejercicio 4: Validar numero de telefono colombiano con regex y excepcion propia.
 *
 * Regla: 7 a 15 digitos, solo numeros, sin espacios ni simbolos.
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej04_ValidarTelefono extends JFrame {

    public static class ExcepcionTelefonoInvalido extends Exception {
        public ExcepcionTelefonoInvalido(String msg) { super(msg); }
    }

    private static final String REGEX_TELEFONO = "^\\d{7,15}$";

    private final JLabel     lblTel = new JLabel("Telefono:");
    private final JTextField txtTel = new JTextField(20);

    public E3Ej04_ValidarTelefono() {
        super("Ejercicio E3-04 | Validar Telefono");
        setLayout(new FlowLayout());
        add(lblTel);
        add(txtTel);
        setSize(380, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtTel.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtTel.getText().trim());
                    JOptionPane.showMessageDialog(null, "Telefono valido.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionTelefonoInvalido ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Telefono invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String tel) throws ExcepcionTelefonoInvalido {
        if (tel == null || !tel.matches(REGEX_TELEFONO)) {
            throw new ExcepcionTelefonoInvalido(
                    "Telefono invalido. Ingrese entre 7 y 15 digitos (solo numeros).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej04_ValidarTelefono().setVisible(true));
    }
}
