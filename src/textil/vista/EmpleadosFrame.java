package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Administrador;
import textil.modelo.EjecutivoVentas;
import textil.modelo.Empleado;
import textil.modelo.JefeProduccion;

/**
 * RF01 - Gestión de Personal (solo Administrador).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class EmpleadosFrame extends VentanaBase {

    private final JTextField txtDni = new JTextField(12);
    private final JTextField txtNombres = new JTextField(15);
    private final JTextField txtApellidos = new JTextField(15);
    private final JTextField txtUsuario = new JTextField(12);
    private final JPasswordField txtContrasena = new JPasswordField(12);
    private final JComboBox<String> cboRol = new JComboBox<>(new String[]{
        Administrador.ROL, EjecutivoVentas.ROL, JefeProduccion.ROL});
    private final DefaultTableModel modelo = modeloTabla(new String[]{"DNI", "Nombres", "Apellidos", "Usuario", "Rol"});
    private final JTable tabla = crearTabla(modelo);
    private String dniSeleccionado;

    public EmpleadosFrame() {
        super("Gestión de Personal", 820, 520);
        add(titulo("Gestión de Personal"), BorderLayout.NORTH);

        JPanel form = panelFormulario("Datos del empleado");
        agregarCampo(form, 0, 0, "DNI:", txtDni);
        agregarCampo(form, 0, 1, "Usuario:", txtUsuario);
        agregarCampo(form, 1, 0, "Nombres:", txtNombres);
        agregarCampo(form, 1, 1, "Contraseña:", txtContrasena);
        agregarCampo(form, 2, 0, "Apellidos:", txtApellidos);
        agregarCampo(form, 2, 1, "Rol:", cboRol);

        JButton btnRegistrar = boton("Registrar");
        JButton btnModificar = boton("Modificar");
        JButton btnEliminar = boton("Eliminar");
        JButton btnLimpiar = boton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(norte, BorderLayout.NORTH);
        centro.add(scroll(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionar();
            }
        });
        cargarTabla();
    }

    /** Crea el objeto de la subclase correspondiente al rol seleccionado. */
    private Empleado leerFormulario() {
        String dni = texto(txtDni);
        String nombres = texto(txtNombres);
        String apellidos = texto(txtApellidos);
        String usuario = texto(txtUsuario);
        String contrasena = new String(txtContrasena.getPassword());
        String rol = (String) cboRol.getSelectedItem();
        if (EjecutivoVentas.ROL.equals(rol)) {
            return new EjecutivoVentas(dni, nombres, apellidos, usuario, contrasena);
        } else if (JefeProduccion.ROL.equals(rol)) {
            return new JefeProduccion(dni, nombres, apellidos, usuario, contrasena);
        }
        return new Administrador(dni, nombres, apellidos, usuario, contrasena);
    }

    private void registrar() {
        String error = sistema.getEmpleados().registrar(leerFormulario());
        if (error == null) {
            cargarTabla();
            limpiar();
        }
        resultado(error, "Empleado registrado correctamente.");
    }

    private void modificar() {
        if (dniSeleccionado == null) {
            error("Seleccione un empleado de la tabla.");
            return;
        }
        if (resultado(sistema.getEmpleados().modificar(dniSeleccionado, leerFormulario()),
                "Empleado modificado correctamente.")) {
            cargarTabla();
            limpiar();
        }
    }

    private void eliminar() {
        if (dniSeleccionado == null) {
            error("Seleccione un empleado de la tabla.");
            return;
        }
        if (!confirmar("¿Eliminar al empleado con DNI " + dniSeleccionado + "?")) {
            return;
        }
        if (resultado(sistema.getEmpleados().eliminar(dniSeleccionado), "Empleado eliminado.")) {
            cargarTabla();
            limpiar();
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Empleado e = sistema.getEmpleados().buscar((String) modelo.getValueAt(fila, 0));
        if (e == null) {
            return;
        }
        dniSeleccionado = e.getDocumento();
        txtDni.setText(e.getDocumento());
        txtNombres.setText(e.getNombre());
        txtApellidos.setText(e.getApellidos());
        txtUsuario.setText(e.getUsuario());
        txtContrasena.setText(e.getContrasena());
        cboRol.setSelectedItem(e.getRol());
    }

    private void limpiar() {
        dniSeleccionado = null;
        txtDni.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtUsuario.setText("");
        txtContrasena.setText("");
        cboRol.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        Empleado[] lista = sistema.getEmpleados().listar();
        for (int i = 0; i < lista.length; i++) {
            Empleado e = lista[i];
            modelo.addRow(new Object[]{e.getDocumento(), e.getNombre(), e.getApellidos(), e.getUsuario(), e.getRol()});
        }
    }
}
