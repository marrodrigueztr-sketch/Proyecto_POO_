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
 * E3 - Ejercicio 7: Validar nombre de persona con regex y excepcion propia.
 *
 * Regla: minimo 3 caracteres, solo letras (incluye tildes) y espacios.
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej07_ValidarNombre extends JFrame {

    public static class ExcepcionNombreInvalido extends Exception {
        public ExcepcionNombreInvalido(String msg) { super(msg); }
    }

    private static final String REGEX_NOMBRE = "^[A-Za-zÁÉÍÓÚÑáéíóúñ ]{3,}$";

    private final JLabel     lblNombre = new JLabel("Nombre:");
    private final JTextField txtNombre = new JTextField(28);

    public E3Ej07_ValidarNombre() {
        super("Ejercicio E3-07 | Validar Nombre");
        setLayout(new FlowLayout());
        add(lblNombre);
        add(txtNombre);
        setSize(430, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtNombre.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    validar(txtNombre.getText().trim());
                    JOptionPane.showMessageDialog(null, "Nombre valido.", "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionNombreInvalido ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Nombre invalido",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void validar(String nombre) throws ExcepcionNombreInvalido {
        if (nombre == null || nombre.isBlank()) {
            throw new ExcepcionNombreInvalido("El nombre es obligatorio.");
        }
        if (!nombre.matches(REGEX_NOMBRE)) {
            throw new ExcepcionNombreInvalido(
                    "Nombre invalido. Debe tener al menos 3 letras y no contener numeros ni simbolos.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej07_ValidarNombre().setVisible(true));
    }
}
