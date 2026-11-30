package textil.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import textil.modelo.Empleado;

/**
 * RF09 - Inicio de sesión con usuario y contraseña.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class LoginFrame extends VentanaBase {

    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtContrasena = new JPasswordField(15);
    private int intentosFallidos = 0;

    public LoginFrame() {
        super("Inicio de sesión", 420, 330);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JLabel lblTitulo = titulo("Confecciones Textiles Gamarra");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel lblSub = new JLabel("Sistema de Gestión de Producción", SwingConstants.CENTER);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(lblTitulo, BorderLayout.CENTER);
        cabecera.add(lblSub, BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);

        JPanel form = panelFormulario("Ingrese sus credenciales");
        agregarCampo(form, 0, "Usuario:", txtUsuario);
        agregarCampo(form, 1, "Contraseña:", txtContrasena);
        add(form, BorderLayout.CENTER);

        JButton btnIngresar = boton("Ingresar");
        JButton btnSalir = boton("Salir");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnIngresar);
        botones.add(btnSalir);
        JLabel ayuda = new JLabel("<html><center>Usuarios de prueba: admin/admin123, ventas/ventas123, "
                + "produccion/prod123</center></html>", SwingConstants.CENTER);
        ayuda.setFont(ayuda.getFont().deriveFont(Font.ITALIC, 11f));
        ayuda.setForeground(Color.GRAY);
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(botones, BorderLayout.NORTH);
        sur.add(ayuda, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        btnIngresar.addActionListener(e -> ingresar());
        txtContrasena.addActionListener(e -> ingresar());
        btnSalir.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void ingresar() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        if (usuario.isEmpty() || contrasena.isEmpty()) {
            error("Ingrese usuario y contraseña.");
            return;
        }
        Empleado e = sistema.iniciarSesion(usuario, contrasena);
        if (e == null) {
            intentosFallidos++;
            txtContrasena.setText("");
            if (intentosFallidos >= 3) {
                error("Acceso denegado. Ha superado el número de intentos permitidos.");
                System.exit(0);
            }
            error("Acceso denegado: usuario o contraseña incorrectos. Intento " + intentosFallidos + " de 3.");
            return;
        }
        new MenuPrincipalFrame().setVisible(true);
        dispose();
    }
}
