package EJERCICIOS;

import java.awt.FlowLayout;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * E3 - Ejercicio 5: Validar fecha con formato DD/MM/AAAA con regex y excepcion propia.
 *
 * Verifica que el formato sea DD/MM/AAAA y que la fecha exista en el calendario.
 * Evento: MouseWheelMoved sobre el campo dispara la validacion.
 *
 * @author Grupo 1
 */
public class E3Ej05_ValidarFecha extends JFrame {

    public static class ExcepcionFechaInvalida extends Exception {
        public ExcepcionFechaInvalida(String msg) { super(msg); }
    }

    private static final String REGEX_FECHA = "^\\d{2}/\\d{2}/\\d{4}$";
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final JLabel     lblFecha = new JLabel("Fecha (DD/MM/AAAA):");
    private final JTextField txtFecha = new JTextField(15);

    public E3Ej05_ValidarFecha() {
        super("Ejercicio E3-05 | Validar Fecha");
        setLayout(new FlowLayout());
        add(lblFecha);
        add(txtFecha);
        setSize(400, 90);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtFecha.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                try {
                    LocalDate fecha = validar(txtFecha.getText().trim());
                    JOptionPane.showMessageDialog(null, "Fecha valida: " + fecha, "OK",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (ExcepcionFechaInvalida ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Fecha invalida",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static LocalDate validar(String fecha) throws ExcepcionFechaInvalida {
        if (fecha == null || !fecha.matches(REGEX_FECHA)) {
            throw new ExcepcionFechaInvalida("Formato incorrecto. Use DD/MM/AAAA (ej. 05/12/2026).");
        }
        try {
            return LocalDate.parse(fecha, FORMATO);
        } catch (DateTimeParseException e) {
            throw new ExcepcionFechaInvalida("La fecha no existe en el calendario (ej. 31/02/2026).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new E3Ej05_ValidarFecha().setVisible(true));
    }
}
