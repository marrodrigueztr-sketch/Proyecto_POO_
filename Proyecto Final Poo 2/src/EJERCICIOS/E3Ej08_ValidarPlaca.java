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
 * E3 - Ejercicio 8: Validar placa de vehiculo colombiana con regex y excepcion propia.
 *
 * Formato moto:  3 letras + 2 numeros + 1 letra   (ej. ABC12D)
 * Formato carro: 3 letras + 3 numeros              (ej. ABC123)
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej08_ValidarPlaca extends JFrame {

    public static class ExcepcionPlacaInvalida extends Exception {
        public ExcepcionPlacaInvalida(String msg) { super(msg); }
    }

    // Acepta ambos formatos colombianos
    private static final String REGEX_PLACA = "^[A-Za-z]{3}(\\d{3}|\\d{2}[A-Za-z])$";

    private final JLabel     lblPlaca = new JLabel("Placa:");
    private final JTextField txtPlaca = new JTextField(12);

    public E3Ej08_ValidarPlaca() {
        super("Ejercicio E3-08 | Validar Placa");
        setLayout(new FlowLayout());
        add(lblPlaca);
        add(txtPlaca);
        setSize(340, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtPlaca.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    String placa = validar(txtPlaca.getText().trim());
                    JOptionPane.showMessageDialog(null, "Placa valida: " + placa, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionPlacaInvalida ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Placa invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static String validar(String placa) throws ExcepcionPlacaInvalida {
        String p = placa == null ? "" : placa.toUpperCase();
        if (!p.matches(REGEX_PLACA)) {
            throw new ExcepcionPlacaInvalida(
                    "Placa invalida. Formato carro: ABC123. Formato moto: ABC12D.");
        }
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej08_ValidarPlaca().setVisible(true));
    }
}
