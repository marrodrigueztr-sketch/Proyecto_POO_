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
 * E3 - Ejercicio 6: Validar SKU de producto con regex y excepcion propia.
 *
 * Formato obligatorio: AAA-0000 (3 letras, guion, 4 numeros).
 * Ejemplo valido: ELT-4012, PER-1001.
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej06_ValidarSku extends JFrame {

    public static class ExcepcionSkuInvalido extends Exception {
        public ExcepcionSkuInvalido(String msg) { super(msg); }
    }

    private static final String REGEX_SKU = "^[A-Za-z]{3}-\\d{4}$";

    private final JLabel     lblSku = new JLabel("SKU del producto:");
    private final JTextField txtSku = new JTextField(15);

    public E3Ej06_ValidarSku() {
        super("Ejercicio E3-06 | Validar SKU");
        setLayout(new FlowLayout());
        add(lblSku);
        add(txtSku);
        setSize(380, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtSku.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    String sku = validar(txtSku.getText().trim());
                    JOptionPane.showMessageDialog(null, "SKU valido: " + sku, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionSkuInvalido ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "SKU invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static String validar(String sku) throws ExcepcionSkuInvalido {
        String s = sku == null ? "" : sku.toUpperCase();
        if (!s.matches(REGEX_SKU)) {
            throw new ExcepcionSkuInvalido(
                    "SKU invalido. Debe tener 3 letras, un guion y 4 numeros (ej. ELT-4012).");
        }
        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej06_ValidarSku().setVisible(true));
    }
}
