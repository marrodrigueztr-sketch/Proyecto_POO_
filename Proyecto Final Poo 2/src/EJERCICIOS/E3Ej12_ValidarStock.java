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
 * E3 - Ejercicio 12: Validar el stock de un producto con regex y excepcion propia.
 *
 * Regla: numero entero de cero o mas (el stock puede ser 0, nunca negativo).
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej12_ValidarStock extends JFrame {

    public static class ExcepcionStockInvalido extends Exception {
        public ExcepcionStockInvalido(String msg) { super(msg); }
    }

    // Solo digitos enteros, sin signo ni decimales
    private static final String REGEX_STOCK = "^\\d+$";

    private final JLabel     lblStock = new JLabel("Stock actual:");
    private final JTextField txtStock = new JTextField(12);

    public E3Ej12_ValidarStock() {
        super("Ejercicio E3-12 | Validar Stock");
        setLayout(new FlowLayout());
        add(lblStock);
        add(txtStock);
        setSize(360, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtStock.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    int stock = validar(txtStock.getText().trim());
                    JOptionPane.showMessageDialog(null, "Stock valido: " + stock, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionStockInvalido ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Stock invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static int validar(String texto) throws ExcepcionStockInvalido {
        if (texto == null || texto.isEmpty()) {
            throw new ExcepcionStockInvalido("El stock es obligatorio.");
        }
        if (!texto.matches(REGEX_STOCK)) {
            throw new ExcepcionStockInvalido(
                    "Stock invalido. Use un numero entero de 0 o mas (sin decimales ni negativos).");
        }
        return Integer.parseInt(texto);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej12_ValidarStock().setVisible(true));
    }
}
