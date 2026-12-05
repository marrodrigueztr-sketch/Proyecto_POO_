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
 * E3 - Ejercicio 9: Validar numero de cedula colombiana con regex y excepcion propia.
 *
 * Regla: entre 6 y 10 digitos, solo numeros, sin puntos ni espacios.
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej09_ValidarCedula extends JFrame {

    public static class ExcepcionCedulaInvalida extends Exception {
        public ExcepcionCedulaInvalida(String msg) { super(msg); }
    }

    private static final String REGEX_CEDULA = "^\\d{6,10}$";

    private final JLabel     lblCedula = new JLabel("Cedula:");
    private final JTextField txtCedula = new JTextField(15);

    public E3Ej09_ValidarCedula() {
        super("Ejercicio E3-09 | Validar Cedula");
        setLayout(new FlowLayout());
        add(lblCedula);
        add(txtCedula);
        setSize(360, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtCedula.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtCedula.getText().trim());
                    JOptionPane.showMessageDialog(null, "Cedula valida.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionCedulaInvalida ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Cedula invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String cedula) throws ExcepcionCedulaInvalida {
        if (cedula == null || !cedula.matches(REGEX_CEDULA)) {
            throw new ExcepcionCedulaInvalida(
                    "Cedula invalida. Debe tener entre 6 y 10 digitos (sin puntos ni espacios).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej09_ValidarCedula().setVisible(true));
    }
}
