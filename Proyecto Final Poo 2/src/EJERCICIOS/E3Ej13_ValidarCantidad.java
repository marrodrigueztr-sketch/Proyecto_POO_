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
 * E3 - Ejercicio 13: Validar la cantidad de un movimiento logistico con regex y excepcion propia.
 *
 * Regla: numero entero mayor que cero (un movimiento mueve al menos 1 unidad).
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej13_ValidarCantidad extends JFrame {

    public static class ExcepcionCantidadInvalida extends Exception {
        public ExcepcionCantidadInvalida(String msg) { super(msg); }
    }

    // Solo digitos enteros, sin signo ni decimales
    private static final String REGEX_CANTIDAD = "^\\d+$";

    private final JLabel     lblCantidad = new JLabel("Cantidad del movimiento:");
    private final JTextField txtCantidad = new JTextField(12);

    public E3Ej13_ValidarCantidad() {
        super("Ejercicio E3-13 | Validar Cantidad");
        setLayout(new FlowLayout());
        add(lblCantidad);
        add(txtCantidad);
        setSize(420, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtCantidad.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    int cantidad = validar(txtCantidad.getText().trim());
                    JOptionPane.showMessageDialog(null, "Cantidad valida: " + cantidad, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionCantidadInvalida ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Cantidad invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static int validar(String texto) throws ExcepcionCantidadInvalida {
        if (texto == null || texto.isEmpty()) {
            throw new ExcepcionCantidadInvalida("La cantidad es obligatoria.");
        }
        if (!texto.matches(REGEX_CANTIDAD)) {
            throw new ExcepcionCantidadInvalida(
                    "Cantidad invalida. Use un numero entero (sin decimales ni negativos).");
        }
        int cantidad = Integer.parseInt(texto);
        if (cantidad <= 0) {
            throw new ExcepcionCantidadInvalida("La cantidad debe ser mayor que cero.");
        }
        return cantidad;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej13_ValidarCantidad().setVisible(true));
    }
}
