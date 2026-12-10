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
 * E3 - Ejercicio 11: Validar el precio de un producto con regex y excepcion propia.
 *
 * Regla: numero positivo mayor que cero, admite decimales (ej. 1800000 o 4500.50).
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej11_ValidarPrecio extends JFrame {

    public static class ExcepcionPrecioInvalido extends Exception {
        public ExcepcionPrecioInvalido(String msg) { super(msg); }
    }

    // Solo digitos, con un punto decimal opcional (sin signo negativo)
    private static final String REGEX_PRECIO = "^\\d+(\\.\\d{1,2})?$";

    private final JLabel     lblPrecio = new JLabel("Precio del producto:");
    private final JTextField txtPrecio = new JTextField(15);

    public E3Ej11_ValidarPrecio() {
        super("Ejercicio E3-11 | Validar Precio");
        setLayout(new FlowLayout());
        add(lblPrecio);
        add(txtPrecio);
        setSize(420, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtPrecio.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    float precio = validar(txtPrecio.getText().trim());
                    JOptionPane.showMessageDialog(null, "Precio valido: $" + precio, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionPrecioInvalido ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Precio invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static float validar(String texto) throws ExcepcionPrecioInvalido {
        if (texto == null || texto.isEmpty()) {
            throw new ExcepcionPrecioInvalido("El precio es obligatorio.");
        }
        if (!texto.matches(REGEX_PRECIO)) {
            throw new ExcepcionPrecioInvalido(
                    "Precio invalido. Use solo numeros positivos (ej. 1800000 o 4500.50).");
        }
        float precio = Float.parseFloat(texto);
        if (precio <= 0) {
            throw new ExcepcionPrecioInvalido("El precio debe ser mayor que cero.");
        }
        return precio;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej11_ValidarPrecio().setVisible(true));
    }
}
