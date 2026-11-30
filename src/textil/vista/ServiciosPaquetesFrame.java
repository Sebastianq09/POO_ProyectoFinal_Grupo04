package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.ModeloPrenda;
import textil.modelo.PaquetePromocional;
import textil.modelo.ServicioAcabado;

/**
 * RF04 - Servicios de acabado y paquetes promocionales (solo Administrador).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class ServiciosPaquetesFrame extends VentanaBase {

    // ---- servicios
    private final JTextField txtSCodigo = new JTextField(8);
    private final JTextField txtSNombre = new JTextField(18);
    private final JTextField txtSPrecio = new JTextField(6);
    private final JTextField txtSCosto = new JTextField(6);
    private final JCheckBox chkAcabado = new JCheckBox("Requiere etapa de acabado (estampado/bordado)");
    private final JCheckBox chkLogo = new JCheckBox("Aplica logo (precio especial institucional)");
    private final DefaultTableModel modeloServ = modeloTabla(new String[]{"Código", "Nombre", "Precio/prenda",
        "Costo/prenda", "Etapa acabado", "Logo"});
    private final JTable tablaServ = crearTabla(modeloServ);
    private String servSeleccionado;

    // ---- paquetes
    private final JTextField txtPCodigo = new JTextField(8);
    private final JTextField txtPNombre = new JTextField(18);
    private final JTextField txtPPrecio = new JTextField(8);
    private final JComboBox<ModeloPrenda> cboModelo = new JComboBox<>();
    private final JTextField txtPCant = new JTextField("1", 3);
    private final JComboBox<ServicioAcabado> cboServicio = new JComboBox<>();
    private final DefaultListModel<String> listaContenido = new DefaultListModel<>();
    private final JLabel lblPrecioRegular = new JLabel("Precio regular: S/ 0.00");
    private final DefaultTableModel modeloPaq = modeloTabla(new String[]{"Código", "Nombre", "Contenido",
        "Prendas", "Precio regular", "Precio promocional", "Ahorro", "Disponible"});
    private final JTable tablaPaq = crearTabla(modeloPaq);
    private PaquetePromocional borrador = new PaquetePromocional("", "", 0);
    private String paqSeleccionado;

    public ServiciosPaquetesFrame() {
        super("Servicios y Paquetes", 1100, 650);
        add(titulo("Servicios de Acabado y Paquetes Promocionales"), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Servicios de acabado", crearPanelServicios());
        tabs.addTab("Paquetes promocionales", crearPanelPaquetes());
        tabs.addChangeListener(e -> recargarCombos());
        add(tabs, BorderLayout.CENTER);
        cargarServicios();
        cargarPaquetes();
        recargarCombos();
    }

    // ================================================================ SERVICIOS

    private JPanel crearPanelServicios() {
        JPanel form = panelFormulario("Datos del servicio");
        agregarCampo(form, 0, 0, "Código:", txtSCodigo);
        agregarCampo(form, 0, 1, "Nombre:", txtSNombre);
        agregarCampo(form, 1, 0, "Precio por prenda (S/):", txtSPrecio);
        agregarCampo(form, 1, 1, "Costo por prenda (S/):", txtSCosto);
        agregarCampo(form, 2, 0, "", chkAcabado);
        agregarCampo(form, 2, 1, "", chkLogo);

        JButton r = boton("Registrar");
        JButton m = boton("Modificar");
        JButton e = boton("Eliminar");
        JButton l = boton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(r);
        botones.add(m);
        botones.add(e);
        botones.add(l);
        r.addActionListener(ev -> registrarServicio());
        m.addActionListener(ev -> modificarServicio());
        e.addActionListener(ev -> eliminarServicio());
        l.addActionListener(ev -> limpiarServicio());
        tablaServ.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                seleccionarServicio();
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout());
        p.add(norte, BorderLayout.NORTH);
        p.add(scroll(tablaServ), BorderLayout.CENTER);
        return p;
    }

    private ServicioAcabado leerServicio() {
        return new ServicioAcabado(texto(txtSCodigo), texto(txtSNombre), leerDouble(txtSPrecio, "Precio"),
                leerDouble(txtSCosto, "Costo"), chkAcabado.isSelected(), chkLogo.isSelected());
    }

    private void registrarServicio() {
        try {
            if (resultado(sistema.getServicios().registrarServicio(leerServicio()), "Servicio registrado.")) {
                cargarServicios();
                limpiarServicio();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void modificarServicio() {
        if (servSeleccionado == null) {
            error("Seleccione un servicio de la tabla.");
            return;
        }
        try {
            if (resultado(sistema.getServicios().modificarServicio(servSeleccionado, leerServicio()),
                    "Servicio modificado.")) {
                cargarServicios();
                cargarPaquetes();
                limpiarServicio();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminarServicio() {
        if (servSeleccionado == null) {
            error("Seleccione un servicio de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar el servicio " + servSeleccionado + "?")
                && resultado(sistema.getServicios().eliminarServicio(servSeleccionado), "Servicio eliminado.")) {
            cargarServicios();
            limpiarServicio();
        }
    }

    private void seleccionarServicio() {
        int fila = tablaServ.getSelectedRow();
        if (fila < 0) {
            return;
        }
        ServicioAcabado s = sistema.getServicios().buscarServicio((String) modeloServ.getValueAt(fila, 0));
        if (s == null) {
            return;
        }
        servSeleccionado = s.getCodigo();
        txtSCodigo.setText(s.getCodigo());
        txtSCodigo.setEditable(false);
        txtSNombre.setText(s.getNombre());
        txtSPrecio.setText(String.valueOf(s.getPrecioPorPrenda()));
        txtSCosto.setText(String.valueOf(s.getCostoPorPrenda()));
        chkAcabado.setSelected(s.isRequiereEtapaAcabado());
        chkLogo.setSelected(s.isEsLogo());
    }

    private void limpiarServicio() {
        servSeleccionado = null;
        txtSCodigo.setEditable(true);
        txtSCodigo.setText("");
        txtSNombre.setText("");
        txtSPrecio.setText("");
        txtSCosto.setText("");
        chkAcabado.setSelected(false);
        chkLogo.setSelected(false);
        tablaServ.clearSelection();
    }

    private void cargarServicios() {
        modeloServ.setRowCount(0);
        ServicioAcabado[] lista = sistema.getServicios().listarServicios();
        for (int i = 0; i < lista.length; i++) {
            ServicioAcabado s = lista[i];
            modeloServ.addRow(new Object[]{s.getCodigo(), s.getNombre(), fmt(s.getPrecioPorPrenda()),
                fmt(s.getCostoPorPrenda()), s.isRequiereEtapaAcabado() ? "Sí" : "No", s.isEsLogo() ? "Sí" : "No"});
        }
    }

    // ================================================================ PAQUETES

    private JPanel crearPanelPaquetes() {
        JPanel form = panelFormulario("Datos del paquete");
        agregarCampo(form, 0, 0, "Código:", txtPCodigo);
        agregarCampo(form, 0, 1, "Nombre:", txtPNombre);
        agregarCampo(form, 0, 2, "Precio promocional (S/):", txtPPrecio);

        JPanel composicion = new JPanel(new BorderLayout(5, 5));
        composicion.setBorder(javax.swing.BorderFactory.createTitledBorder("Composición del paquete"));
        JPanel agregar = new JPanel(new GridLayout(2, 1));
        JPanel filaPrenda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAgregarPrenda = boton("Agregar prenda");
        filaPrenda.add(new JLabel("Prenda:"));
        filaPrenda.add(cboModelo);
        filaPrenda.add(new JLabel("Cantidad:"));
        filaPrenda.add(txtPCant);
        filaPrenda.add(btnAgregarPrenda);
        JPanel filaServ = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAgregarServ = boton("Agregar servicio");
        JButton btnVaciar = boton("Vaciar composición");
        filaServ.add(new JLabel("Servicio:"));
        filaServ.add(cboServicio);
        filaServ.add(btnAgregarServ);
        filaServ.add(btnVaciar);
        agregar.add(filaPrenda);
        agregar.add(filaServ);
        composicion.add(agregar, BorderLayout.NORTH);
        JList<String> lista = new JList<>(listaContenido);
        lista.setVisibleRowCount(4);
        composicion.add(scroll(lista), BorderLayout.CENTER);
        composicion.add(lblPrecioRegular, BorderLayout.SOUTH);

        JButton r = boton("Registrar");
        JButton m = boton("Modificar");
        JButton e = boton("Eliminar");
        JButton l = boton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(r);
        botones.add(m);
        botones.add(e);
        botones.add(l);

        btnAgregarPrenda.addActionListener(ev -> agregarPrendaBorrador());
        btnAgregarServ.addActionListener(ev -> agregarServicioBorrador());
        btnVaciar.addActionListener(ev -> {
            borrador = new PaquetePromocional("", "", 0);
            mostrarBorrador();
        });
        r.addActionListener(ev -> registrarPaquete());
        m.addActionListener(ev -> modificarPaquete());
        e.addActionListener(ev -> eliminarPaquete());
        l.addActionListener(ev -> limpiarPaquete());
        tablaPaq.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                seleccionarPaquete();
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.NORTH);
        norte.add(composicion, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout());
        p.add(norte, BorderLayout.NORTH);
        p.add(scroll(tablaPaq), BorderLayout.CENTER);
        return p;
    }

    private void recargarCombos() {
        cboModelo.removeAllItems();
        ModeloPrenda[] modelos = sistema.getModelos().listarActivos();
        for (int i = 0; i < modelos.length; i++) {
            cboModelo.addItem(modelos[i]);
        }
        cboServicio.removeAllItems();
        ServicioAcabado[] servs = sistema.getServicios().listarServicios();
        for (int i = 0; i < servs.length; i++) {
            cboServicio.addItem(servs[i]);
        }
    }

    private void agregarPrendaBorrador() {
        try {
            ModeloPrenda m = (ModeloPrenda) cboModelo.getSelectedItem();
            int cant = leerEntero(txtPCant, "Cantidad");
            if (m == null || cant <= 0) {
                error("Seleccione una prenda e ingrese una cantidad mayor a cero.");
                return;
            }
            if (!borrador.agregarPrenda(m, cant)) {
                error("No se pudo agregar la prenda (máximo " + PaquetePromocional.MAX_ELEMENTOS + ").");
            }
            mostrarBorrador();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void agregarServicioBorrador() {
        ServicioAcabado s = (ServicioAcabado) cboServicio.getSelectedItem();
        if (s == null || !borrador.agregarServicio(s)) {
            error("El servicio ya está incluido o no es válido.");
            return;
        }
        mostrarBorrador();
    }

    private void mostrarBorrador() {
        listaContenido.clear();
        for (int i = 0; i < borrador.getCantidadPrendas(); i++) {
            listaContenido.addElement(borrador.getCantidadDePrenda(i) + " x " + borrador.getPrenda(i));
        }
        for (int i = 0; i < borrador.getCantidadServicios(); i++) {
            listaContenido.addElement("Servicio: " + borrador.getServicio(i));
        }
        lblPrecioRegular.setText(String.format("Precio regular (suma de elementos): S/ %.2f   |   Prendas por paquete: %d",
                borrador.getPrecioRegular(), borrador.getPrendasPorPaquete()));
    }

    /** Construye el paquete definitivo copiando la composición del borrador. */
    private PaquetePromocional leerPaquete() {
        PaquetePromocional p = new PaquetePromocional(texto(txtPCodigo), texto(txtPNombre),
                leerDouble(txtPPrecio, "Precio promocional"));
        for (int i = 0; i < borrador.getCantidadPrendas(); i++) {
            p.agregarPrenda(borrador.getPrenda(i), borrador.getCantidadDePrenda(i));
        }
        for (int i = 0; i < borrador.getCantidadServicios(); i++) {
            p.agregarServicio(borrador.getServicio(i));
        }
        return p;
    }

    private void registrarPaquete() {
        try {
            if (resultado(sistema.getServicios().registrarPaquete(leerPaquete()), "Paquete registrado.")) {
                cargarPaquetes();
                limpiarPaquete();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void modificarPaquete() {
        if (paqSeleccionado == null) {
            error("Seleccione un paquete de la tabla.");
            return;
        }
        try {
            if (resultado(sistema.getServicios().modificarPaquete(paqSeleccionado, leerPaquete()),
                    "Paquete modificado.")) {
                cargarPaquetes();
                limpiarPaquete();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminarPaquete() {
        if (paqSeleccionado == null) {
            error("Seleccione un paquete de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar el paquete " + paqSeleccionado + "?")
                && resultado(sistema.getServicios().eliminarPaquete(paqSeleccionado), "Paquete eliminado.")) {
            cargarPaquetes();
            limpiarPaquete();
        }
    }

    private void seleccionarPaquete() {
        int fila = tablaPaq.getSelectedRow();
        if (fila < 0) {
            return;
        }
        PaquetePromocional p = sistema.getServicios().buscarPaquete((String) modeloPaq.getValueAt(fila, 0));
        if (p == null) {
            return;
        }
        paqSeleccionado = p.getCodigo();
        txtPCodigo.setText(p.getCodigo());
        txtPNombre.setText(p.getNombre());
        txtPPrecio.setText(String.valueOf(p.getPrecioPromocional()));
        borrador = new PaquetePromocional("", "", 0);
        for (int i = 0; i < p.getCantidadPrendas(); i++) {
            borrador.agregarPrenda(p.getPrenda(i), p.getCantidadDePrenda(i));
        }
        for (int i = 0; i < p.getCantidadServicios(); i++) {
            borrador.agregarServicio(p.getServicio(i));
        }
        mostrarBorrador();
    }

    private void limpiarPaquete() {
        paqSeleccionado = null;
        txtPCodigo.setText("");
        txtPNombre.setText("");
        txtPPrecio.setText("");
        borrador = new PaquetePromocional("", "", 0);
        mostrarBorrador();
        tablaPaq.clearSelection();
    }

    private void cargarPaquetes() {
        modeloPaq.setRowCount(0);
        PaquetePromocional[] lista = sistema.getServicios().listarPaquetes();
        for (int i = 0; i < lista.length; i++) {
            PaquetePromocional p = lista[i];
            modeloPaq.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getContenido(), p.getPrendasPorPaquete(),
                fmt(p.getPrecioRegular()), fmt(p.getPrecioPromocional()),
                fmt(p.getPrecioRegular() - p.getPrecioPromocional()), p.estaDisponible() ? "Sí" : "No"});
        }
    }
}
