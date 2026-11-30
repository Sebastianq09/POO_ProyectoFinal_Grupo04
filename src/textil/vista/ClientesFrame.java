package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Cliente;
import textil.modelo.ClienteInstitucional;
import textil.modelo.ClienteMayorista;
import textil.modelo.ClienteMinorista;

/**
 * RF03 - Gestión de Clientes (Ejecutivo de Ventas).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class ClientesFrame extends VentanaBase {

    private final JTextField txtDocumento = new JTextField(12);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(10);
    private final JTextField txtCorreo = new JTextField(20);
    private final JTextField txtDireccion = new JTextField(25);
    private final JComboBox<String> cboTipo = new JComboBox<>(new String[]{
        ClienteMinorista.TIPO, ClienteMayorista.TIPO, ClienteInstitucional.TIPO});
    private final DefaultTableModel modelo = modeloTabla(new String[]{"Documento", "Nombres / Razón social",
        "Teléfono", "Correo", "Dirección", "Tipo", "Beneficio"});
    private final JTable tabla = crearTabla(modelo);
    private String docSeleccionado;

    public ClientesFrame() {
        super("Gestión de Clientes", 1000, 560);
        add(titulo("Gestión de Clientes"), BorderLayout.NORTH);

        JPanel form = panelFormulario("Datos del cliente");
        agregarCampo(form, 0, 0, "DNI / RUC:", txtDocumento);
        agregarCampo(form, 0, 1, "Tipo de cliente:", cboTipo);
        agregarCampo(form, 1, 0, "Nombres o razón social:", txtNombre);
        agregarCampo(form, 1, 1, "Teléfono:", txtTelefono);
        agregarCampo(form, 2, 0, "Correo electrónico:", txtCorreo);
        agregarCampo(form, 2, 1, "Dirección:", txtDireccion);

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

    private Cliente leerFormulario() {
        String doc = texto(txtDocumento);
        String nom = texto(txtNombre);
        String tel = texto(txtTelefono);
        String cor = texto(txtCorreo);
        String dir = texto(txtDireccion);
        String tipo = (String) cboTipo.getSelectedItem();
        if (ClienteMayorista.TIPO.equals(tipo)) {
            return new ClienteMayorista(doc, nom, tel, cor, dir);
        } else if (ClienteInstitucional.TIPO.equals(tipo)) {
            return new ClienteInstitucional(doc, nom, tel, cor, dir);
        }
        return new ClienteMinorista(doc, nom, tel, cor, dir);
    }

    private void registrar() {
        String error = sistema.getClientes().registrar(leerFormulario());
        if (error == null) {
            cargarTabla();
            limpiar();
        }
        resultado(error, "Cliente registrado correctamente.");
    }

    private void modificar() {
        if (docSeleccionado == null) {
            error("Seleccione un cliente de la tabla.");
            return;
        }
        if (resultado(sistema.getClientes().modificar(docSeleccionado, leerFormulario()),
                "Cliente modificado correctamente.")) {
            cargarTabla();
            limpiar();
        }
    }

    private void eliminar() {
        if (docSeleccionado == null) {
            error("Seleccione un cliente de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar al cliente " + docSeleccionado + "?")
                && resultado(sistema.getClientes().eliminar(docSeleccionado), "Cliente eliminado.")) {
            cargarTabla();
            limpiar();
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Cliente c = sistema.getClientes().buscar((String) modelo.getValueAt(fila, 0));
        if (c == null) {
            return;
        }
        docSeleccionado = c.getDocumento();
        txtDocumento.setText(c.getDocumento());
        txtNombre.setText(c.getNombre());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtDireccion.setText(c.getDireccion());
        cboTipo.setSelectedItem(c.getTipo());
    }

    private void limpiar() {
        docSeleccionado = null;
        txtDocumento.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        cboTipo.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        Cliente[] lista = sistema.getClientes().listar();
        for (int i = 0; i < lista.length; i++) {
            Cliente c = lista[i];
            modelo.addRow(new Object[]{c.getDocumento(), c.getNombre(), c.getTelefono(), c.getCorreo(),
                c.getDireccion(), c.getTipo(), c.descripcionDescuento()});
        }
    }
}
