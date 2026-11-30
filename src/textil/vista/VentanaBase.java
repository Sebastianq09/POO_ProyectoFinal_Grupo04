package textil.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import textil.gestor.Sistema;

/**
 * Ventana base de la aplicación. Todas las ventanas heredan de ella los
 * métodos comunes para mensajes, tablas y formularios.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public abstract class VentanaBase extends JFrame {

    public static final Color COLOR_PRIMARIO = new Color(33, 75, 120);
    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 18);

    protected final Sistema sistema = Sistema.getInstancia();

    public VentanaBase(String titulo, int ancho, int alto) {
        super(titulo + " - Sistema Textil Gamarra");
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    // ------------------------------------------------------------ mensajes

    protected void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void info(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Muestra el resultado de una operación de un gestor: null = éxito. */
    protected boolean resultado(String error, String mensajeExito) {
        if (error != null) {
            error(error);
            return false;
        }
        info(mensajeExito);
        return true;
    }

    // ------------------------------------------------------------ componentes

    protected static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_TITULO);
        l.setForeground(COLOR_PRIMARIO);
        return l;
    }

    protected static DefaultTableModel modeloTabla(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    protected static JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setAutoCreateRowSorter(false);
        return tabla;
    }

    protected static JScrollPane scroll(Component c) {
        return new JScrollPane(c);
    }

    protected static JPanel panelFormulario(String titulo) {
        JPanel p = new JPanel(new GridBagLayout());
        if (titulo != null) {
            p.setBorder(BorderFactory.createTitledBorder(titulo));
        }
        return p;
    }

    /** Agrega una fila "etiqueta: componente" a un panel con GridBagLayout. */
    protected static void agregarCampo(JPanel panel, int fila, String etiqueta, Component componente) {
        agregarCampo(panel, fila, 0, etiqueta, componente);
    }

    protected static void agregarCampo(JPanel panel, int fila, int columna, String etiqueta, Component componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.gridy = fila;
        c.gridx = columna * 2;
        c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = columna * 2 + 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(componente, c);
    }

    protected static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        return b;
    }

    // ------------------------------------------------------------ lectura de campos

    protected static String texto(JTextField campo) {
        return campo.getText().trim();
    }

    protected static double leerDouble(JTextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombre + "' debe ser un número.");
        }
    }

    protected static int leerEntero(JTextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombre + "' debe ser un número entero.");
        }
    }

    protected static String fmt(double v) {
        return String.format("%.2f", v);
    }
}
