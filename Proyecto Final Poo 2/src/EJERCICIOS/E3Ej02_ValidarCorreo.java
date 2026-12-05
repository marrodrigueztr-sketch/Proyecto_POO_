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
 * E3 - Ejercicio 2: Validar un correo electronico con regex y excepcion propia.
 *
 * Patron: usuario@dominio.ext (letras, numeros, puntos y guiones).
 * Evento: MouseWheelMoved sobre el campo de texto dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej02_ValidarCorreo extends JFrame {

    public static class ExcepcionCorreoElectronico extends Exception {
        public ExcepcionCorreoElectronico(String msg) { super(msg); }
    }

    private static final String REGEX_CORREO =
            "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";

    private final JLabel lblCorreo = new JLabel("Correo:");
    private final JTextField txtCorreo = new JTextField(35);

    public E3Ej02_ValidarCorreo() {
        super("Ejercicio E3-02 | Validar Correo");
        setLayout(new FlowLayout());
        add(lblCorreo);
        add(txtCorreo);
        setSize(500, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtCorreo.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtCorreo.getText().trim());
                    JOptionPane.showMessageDialog(null, "Correo valido.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionCorreoElectronico ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Correo invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String correo) throws ExcepcionCorreoElectronico {
        if (correo == null || !correo.matches(REGEX_CORREO)) {
            throw new ExcepcionCorreoElectronico("Correo invalido. Formato esperado: usuario@dominio.com");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej02_ValidarCorreo().setVisible(true));
    }
}
