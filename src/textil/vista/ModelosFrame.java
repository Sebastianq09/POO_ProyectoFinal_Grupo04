package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Casaca;
import textil.modelo.Insumo;
import textil.modelo.Jean;
import textil.modelo.ModeloPrenda;
import textil.modelo.Polo;
import textil.modelo.Talla;
import textil.modelo.Tela;

/**
 * RF02 - Gestión de Modelos de Prendas (solo Administrador).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class ModelosFrame extends VentanaBase {

    private final JTextField txtCodigo = new JTextField(8);
    private final JTextField txtNombre = new JTextField(18);
    private final JComboBox<String> cboTipo = new JComboBox<>(new String[]{Polo.TIPO, Jean.TIPO, Casaca.TIPO});
    private final JComboBox<Tela> cboTela = new JComboBox<>();
    private final JTextField[] txtConsumo = new JTextField[Talla.values().length];
    private final JTextField txtMinutos = new JTextField(5);
    private final JTextField txtPrecio = new JTextField(6);
    private final JTextField txtCostura = new JTextField(6);
    private final JLabel lblExtra1 = new JLabel("Costo lavado (S/):");
    private final JTextField txtExtra1 = new JTextField("0", 6);
    private final JLabel lblExtra2 = new JLabel("Costo avíos (S/):");
    private final JTextField txtExtra2 = new JTextField("0", 6);
    private final JComboBox<String> cboEstado = new JComboBox<>(new String[]{"Activo", "Descontinuado"});
    private final JComboBox<Object>[] cboInsumo = crearCombosInsumo();
    private final JTextField[] txtCantInsumo = new JTextField[ModeloPrenda.MAX_INSUMOS];

    private final DefaultTableModel modelo = modeloTabla(new String[]{"Código", "Nombre", "Tipo", "Tela principal",
        "Consumo S/M/L/XL (m)", "Min.", "Precio venta", "Costo prod. (M)", "Detalle costo (M)", "Estado"});
    private final JTable tabla = crearTabla(modelo);
    private String codigoSeleccionado;

    @SuppressWarnings("unchecked")
    private static JComboBox<Object>[] crearCombosInsumo() {
        return new JComboBox[ModeloPrenda.MAX_INSUMOS];
    }

    public ModelosFrame() {
        super("Modelos de Prendas", 1200, 650);
        add(titulo("Gestión de Modelos de Prendas"), BorderLayout.NORTH);

        Tela[] telas = sistema.getInventario().listarTelas();
        for (int i = 0; i < telas.length; i++) {
            cboTela.addItem(telas[i]);
        }

        JPanel form = panelFormulario("Datos del modelo");
        agregarCampo(form, 0, 0, "Código:", txtCodigo);
        agregarCampo(form, 0, 1, "Nombre:", txtNombre);
        agregarCampo(form, 0, 2, "Tipo de prenda:", cboTipo);
        agregarCampo(form, 1, 0, "Tela principal:", cboTela);
        JPanel consumo = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        for (int i = 0; i < txtConsumo.length; i++) {
            txtConsumo[i] = new JTextField(4);
            consumo.add(new JLabel(Talla.values()[i] + ":", JLabel.RIGHT));
            consumo.add(txtConsumo[i]);
        }
        agregarCampo(form, 1, 1, "Consumo por talla (m):", consumo);
        agregarCampo(form, 1, 2, "Estado:", cboEstado);
        agregarCampo(form, 2, 0, "Tiempo confección (min):", txtMinutos);
        agregarCampo(form, 2, 1, "Precio venta unitario (S/):", txtPrecio);
        agregarCampo(form, 2, 2, "Costo costura (S/):", txtCostura);

        JPanel extras = new JPanel(new FlowLayout(FlowLayout.LEFT));
        extras.add(lblExtra1);
        extras.add(txtExtra1);
        extras.add(lblExtra2);
        extras.add(txtExtra2);
        agregarCampo(form, 3, 0, "Costos propios del tipo:", extras);

        JPanel insumos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Insumo[] listaInsumos = sistema.getInventario().listarInsumos();
        for (int i = 0; i < ModeloPrenda.MAX_INSUMOS; i++) {
            cboInsumo[i] = new JComboBox<>();
            cboInsumo[i].addItem("(ninguno)");
            for (int j = 0; j < listaInsumos.length; j++) {
                cboInsumo[i].addItem(listaInsumos[j]);
            }
            txtCantInsumo[i] = new JTextField("1", 3);
            insumos.add(cboInsumo[i]);
            insumos.add(new JLabel("x"));
            insumos.add(txtCantInsumo[i]);
        }
        agregarCampo(form, 4, 0, "Insumos por prenda:", insumos);
        // los paneles de extras e insumos ocupan el ancho completo
        java.awt.GridBagLayout gbl = (java.awt.GridBagLayout) form.getLayout();
        java.awt.GridBagConstraints c = gbl.getConstraints(extras);
        c.gridwidth = 5;
        gbl.setConstraints(extras, c);
        c = gbl.getConstraints(insumos);
        c.gridwidth = 5;
        gbl.setConstraints(insumos, c);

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

        cboTipo.addActionListener(e -> actualizarCamposTipo());
        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionar();
            }
        });
        actualizarCamposTipo();
        cargarTabla();
    }

    /** Muestra solo los costos que aplican a cada tipo de prenda. */
    private void actualizarCamposTipo() {
        String tipo = (String) cboTipo.getSelectedItem();
        if (Jean.TIPO.equals(tipo)) {
            lblExtra1.setText("Costo lavado (S/):");
            lblExtra2.setVisible(false);
            txtExtra2.setVisible(false);
            lblExtra1.setVisible(true);
            txtExtra1.setVisible(true);
        } else if (Casaca.TIPO.equals(tipo)) {
            lblExtra1.setText("Costo forro (S/):");
            lblExtra2.setText("Costo avíos - cierres y broches (S/):");
            lblExtra1.setVisible(true);
            txtExtra1.setVisible(true);
            lblExtra2.setVisible(true);
            txtExtra2.setVisible(true);
        } else {
            lblExtra1.setText("(el Polo solo suma tela y costura)");
            lblExtra1.setVisible(true);
            txtExtra1.setVisible(false);
            lblExtra2.setVisible(false);
            txtExtra2.setVisible(false);
        }
    }

    private ModeloPrenda leerFormulario() {
        String codigo = texto(txtCodigo);
        String nombre = texto(txtNombre);
        Tela tela = (Tela) cboTela.getSelectedItem();
        double[] consumo = new double[Talla.values().length];
        for (int i = 0; i < consumo.length; i++) {
            consumo[i] = leerDouble(txtConsumo[i], "Consumo talla " + Talla.values()[i]);
        }
        int minutos = leerEntero(txtMinutos, "Tiempo de confección");
        double precio = leerDouble(txtPrecio, "Precio de venta");
        double costura = leerDouble(txtCostura, "Costo de costura");
        boolean activo = cboEstado.getSelectedIndex() == 0;
        String tipo = (String) cboTipo.getSelectedItem();

        ModeloPrenda m;
        if (Jean.TIPO.equals(tipo)) {
            m = new Jean(codigo, nombre, tela, consumo, minutos, precio, costura, activo,
                    leerDouble(txtExtra1, "Costo lavado"));
        } else if (Casaca.TIPO.equals(tipo)) {
            m = new Casaca(codigo, nombre, tela, consumo, minutos, precio, costura, activo,
                    leerDouble(txtExtra1, "Costo forro"), leerDouble(txtExtra2, "Costo avíos"));
        } else {
            m = new Polo(codigo, nombre, tela, consumo, minutos, precio, costura, activo);
        }
        for (int i = 0; i < ModeloPrenda.MAX_INSUMOS; i++) {
            Object sel = cboInsumo[i].getSelectedItem();
            if (sel instanceof Insumo) {
                m.agregarInsumo((Insumo) sel, leerEntero(txtCantInsumo[i], "Cantidad de insumo"));
            }
        }
        return m;
    }

    private void registrar() {
        try {
            String error = sistema.getModelos().registrar(leerFormulario());
            if (error == null) {
                cargarTabla();
                limpiar();
            }
            resultado(error, "Modelo registrado correctamente.");
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void modificar() {
        if (codigoSeleccionado == null) {
            error("Seleccione un modelo de la tabla.");
            return;
        }
        try {
            if (resultado(sistema.getModelos().modificar(codigoSeleccionado, leerFormulario()),
                    "Modelo modificado correctamente.")) {
                cargarTabla();
                limpiar();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminar() {
        if (codigoSeleccionado == null) {
            error("Seleccione un modelo de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar el modelo " + codigoSeleccionado + "?")
                && resultado(sistema.getModelos().eliminar(codigoSeleccionado), "Modelo eliminado.")) {
            cargarTabla();
            limpiar();
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        ModeloPrenda m = sistema.getModelos().buscar((String) modelo.getValueAt(fila, 0));
        if (m == null) {
            return;
        }
        codigoSeleccionado = m.getCodigo();
        txtCodigo.setText(m.getCodigo());
        txtNombre.setText(m.getNombre());
        cboTipo.setSelectedItem(m.getTipo());
        cboTela.setSelectedItem(m.getTelaPrincipal());
        for (int i = 0; i < txtConsumo.length; i++) {
            txtConsumo[i].setText(String.valueOf(m.getConsumoPorTalla()[i]));
        }
        txtMinutos.setText(String.valueOf(m.getMinutosConfeccion()));
        txtPrecio.setText(String.valueOf(m.getPrecioVenta()));
        txtCostura.setText(String.valueOf(m.getCostoCostura()));
        txtExtra1.setText("0");
        txtExtra2.setText("0");
        if (m instanceof Jean) {
            txtExtra1.setText(String.valueOf(((Jean) m).getCostoLavado()));
        } else if (m instanceof Casaca) {
            txtExtra1.setText(String.valueOf(((Casaca) m).getCostoForro()));
            txtExtra2.setText(String.valueOf(((Casaca) m).getCostoAvios()));
        }
        cboEstado.setSelectedIndex(m.isActivo() ? 0 : 1);
        for (int i = 0; i < ModeloPrenda.MAX_INSUMOS; i++) {
            if (i < m.getCantidadInsumos()) {
                cboInsumo[i].setSelectedItem(m.getInsumo(i));
                txtCantInsumo[i].setText(String.valueOf(m.getCantidadInsumo(i)));
            } else {
                cboInsumo[i].setSelectedIndex(0);
                txtCantInsumo[i].setText("1");
            }
        }
    }

    private void limpiar() {
        codigoSeleccionado = null;
        txtCodigo.setText("");
        txtNombre.setText("");
        for (int i = 0; i < txtConsumo.length; i++) {
            txtConsumo[i].setText("");
        }
        txtMinutos.setText("");
        txtPrecio.setText("");
        txtCostura.setText("");
        txtExtra1.setText("0");
        txtExtra2.setText("0");
        cboEstado.setSelectedIndex(0);
        for (int i = 0; i < ModeloPrenda.MAX_INSUMOS; i++) {
            cboInsumo[i].setSelectedIndex(0);
            txtCantInsumo[i].setText("1");
        }
        tabla.clearSelection();
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        ModeloPrenda[] lista = sistema.getModelos().listar();
        for (int i = 0; i < lista.length; i++) {
            ModeloPrenda m = lista[i];
            double[] c = m.getConsumoPorTalla();
            modelo.addRow(new Object[]{m.getCodigo(), m.getNombre(), m.getTipo(), m.getTelaPrincipal().getTipo(),
                c[0] + " / " + c[1] + " / " + c[2] + " / " + c[3], m.getMinutosConfeccion(),
                fmt(m.getPrecioVenta()),
                fmt(m.calcularCostoProduccion(Talla.M)), // polimorfismo
                m.getDetalleCosto(Talla.M), m.getEstado()});
        }
    }
}
