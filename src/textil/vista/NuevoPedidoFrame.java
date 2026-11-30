package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Cliente;
import textil.modelo.DetallePaquete;
import textil.modelo.DetallePedido;
import textil.modelo.DetalleServicio;
import textil.modelo.EjecutivoVentas;
import textil.modelo.ModeloPrenda;
import textil.modelo.PaquetePromocional;
import textil.modelo.Pedido;
import textil.modelo.ServicioAcabado;
import textil.modelo.Talla;
import textil.util.Fechas;

/**
 * RF05 - Registro de pedidos de producción (Ejecutivo de Ventas).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class NuevoPedidoFrame extends VentanaBase {

    private final JComboBox<Cliente> cboCliente = new JComboBox<>();
    private final JTextField txtFechaEntrega = new JTextField(10);
    private final JLabel lblCapacidad = new JLabel(" ");

    private final JComboBox<ModeloPrenda> cboModelo = new JComboBox<>();
    private final JComboBox<String> cboColor = new JComboBox<>();
    private final JComboBox<Talla> cboTalla = new JComboBox<>(Talla.values());
    private final JTextField txtCantidad = new JTextField("50", 5);
    private final JLabel lblPrecioModelo = new JLabel(" ");

    private final JComboBox<ServicioAcabado> cboServicio = new JComboBox<>();

    private final JComboBox<PaquetePromocional> cboPaquete = new JComboBox<>();
    private final JComboBox<String> cboColorPaq = new JComboBox<>();
    private final JComboBox<Talla> cboTallaPaq = new JComboBox<>(Talla.values());
    private final JTextField txtCantPaq = new JTextField("10", 5);

    private final DefaultTableModel modeloItems = modeloTabla(new String[]{"Tipo", "Descripción", "Cantidad",
        "Precio unit. (S/)", "Subtotal (S/)"});
    private final JTable tablaItems = crearTabla(modeloItems);
    private final JLabel lblResumen = new JLabel(" ");

    private Pedido pedido;

    public NuevoPedidoFrame() {
        super("Nuevo Pedido", 1050, 720);
        add(titulo("Registro de Pedido de Producción"), BorderLayout.NORTH);

        // ---- cabecera
        JPanel cab = panelFormulario("Datos generales");
        Cliente[] clientes = sistema.getClientes().listar();
        for (int i = 0; i < clientes.length; i++) {
            cboCliente.addItem(clientes[i]);
        }
        txtFechaEntrega.setText(Fechas.formatear(LocalDate.now().plusDays(14)));
        agregarCampo(cab, 0, 0, "Cliente:", cboCliente);
        agregarCampo(cab, 0, 1, "Fecha de entrega (dd/mm/aaaa):", txtFechaEntrega);
        agregarCampo(cab, 1, 0, "Fecha de registro:", new JLabel(Fechas.formatear(LocalDate.now())
                + "   (N° correlativo se asigna al registrar)"));
        agregarCampo(cab, 1, 1, "Capacidad de planta:", lblCapacidad);

        // ---- prendas
        JPanel pPrenda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pPrenda.setBorder(BorderFactory.createTitledBorder("Agregar prenda (modelo, color, talla, cantidad)"));
        ModeloPrenda[] modelos = sistema.getModelos().listarActivos(); // los descontinuados no aparecen
        for (int i = 0; i < modelos.length; i++) {
            cboModelo.addItem(modelos[i]);
        }
        JButton btnAgregarPrenda = boton("Agregar");
        pPrenda.add(cboModelo);
        pPrenda.add(new JLabel("Color:"));
        pPrenda.add(cboColor);
        pPrenda.add(new JLabel("Talla:"));
        pPrenda.add(cboTalla);
        pPrenda.add(new JLabel("Cant.:"));
        pPrenda.add(txtCantidad);
        pPrenda.add(btnAgregarPrenda);
        pPrenda.add(lblPrecioModelo);

        // ---- servicios
        JPanel pServ = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pServ.setBorder(BorderFactory.createTitledBorder("Servicio de acabado (se aplica a todas las prendas sueltas)"));
        ServicioAcabado[] servicios = sistema.getServicios().listarServicios();
        for (int i = 0; i < servicios.length; i++) {
            cboServicio.addItem(servicios[i]);
        }
        JButton btnAgregarServ = boton("Agregar servicio");
        pServ.add(cboServicio);
        pServ.add(btnAgregarServ);

        // ---- paquetes
        JPanel pPaq = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pPaq.setBorder(BorderFactory.createTitledBorder("Paquete promocional (todas sus prendas en la talla y color elegidos)"));
        PaquetePromocional[] paquetes = sistema.getServicios().listarPaquetesDisponibles();
        for (int i = 0; i < paquetes.length; i++) {
            cboPaquete.addItem(paquetes[i]);
        }
        JButton btnAgregarPaq = boton("Agregar paquete");
        pPaq.add(cboPaquete);
        pPaq.add(new JLabel("Color:"));
        pPaq.add(cboColorPaq);
        pPaq.add(new JLabel("Talla:"));
        pPaq.add(cboTallaPaq);
        pPaq.add(new JLabel("Cant.:"));
        pPaq.add(txtCantPaq);
        pPaq.add(btnAgregarPaq);

        JPanel agregar = new JPanel(new GridLayout(3, 1));
        agregar.add(pPrenda);
        agregar.add(pServ);
        agregar.add(pPaq);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(cab, BorderLayout.NORTH);
        norte.add(agregar, BorderLayout.CENTER);

        // ---- detalle y botones
        JButton btnQuitar = boton("Quitar ítem seleccionado");
        JButton btnStock = boton("Consultar stock de telas");
        JButton btnRegistrar = boton("Validar y registrar pedido");
        JButton btnNuevo = boton("Nuevo pedido");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnQuitar);
        botones.add(btnStock);
        botones.add(btnNuevo);
        botones.add(btnRegistrar);
        JPanel sur = new JPanel(new BorderLayout());
        lblResumen.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        sur.add(lblResumen, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(norte, BorderLayout.NORTH);
        centro.add(scroll(tablaItems), BorderLayout.CENTER);
        centro.add(sur, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // ---- eventos
        cboModelo.addActionListener(e -> actualizarColoresModelo());
        cboPaquete.addActionListener(e -> actualizarColoresPaquete());
        cboCliente.addActionListener(e -> actualizarResumen());
        txtFechaEntrega.addActionListener(e -> actualizarCapacidad());
        txtFechaEntrega.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                actualizarCapacidad();
            }
        });
        btnAgregarPrenda.addActionListener(e -> agregarPrenda());
        btnAgregarServ.addActionListener(e -> agregarServicio());
        btnAgregarPaq.addActionListener(e -> agregarPaquete());
        btnQuitar.addActionListener(e -> quitarItem());
        btnStock.addActionListener(e -> new StockTelasFrame().setVisible(true));
        btnNuevo.addActionListener(e -> nuevoPedido());
        btnRegistrar.addActionListener(e -> registrar());

        actualizarColoresModelo();
        actualizarColoresPaquete();
        nuevoPedido();
    }

    private void nuevoPedido() {
        EjecutivoVentas ejecutivo = sistema.getUsuarioActual() instanceof EjecutivoVentas
                ? (EjecutivoVentas) sistema.getUsuarioActual() : null;
        pedido = new Pedido((Cliente) cboCliente.getSelectedItem(), ejecutivo, null);
        cargarItems();
        actualizarCapacidad();
    }

    /** Colores en los que existe la tela principal del modelo seleccionado. */
    private void actualizarColoresModelo() {
        cboColor.removeAllItems();
        ModeloPrenda m = (ModeloPrenda) cboModelo.getSelectedItem();
        if (m == null) {
            return;
        }
        String[] colores = sistema.getInventario().listarColores(m.getTelaPrincipal().getTipo());
        for (int i = 0; i < colores.length; i++) {
            cboColor.addItem(colores[i]);
        }
        lblPrecioModelo.setText(String.format("S/ %.2f c/u", m.getPrecioVenta()));
    }

    /** Colores disponibles en las telas de TODAS las prendas del paquete. */
    private void actualizarColoresPaquete() {
        cboColorPaq.removeAllItems();
        PaquetePromocional p = (PaquetePromocional) cboPaquete.getSelectedItem();
        if (p == null || p.getCantidadPrendas() == 0) {
            return;
        }
        String[] base = sistema.getInventario().listarColores(p.getPrenda(0).getTelaPrincipal().getTipo());
        for (int i = 0; i < base.length; i++) {
            boolean enTodas = true;
            for (int j = 1; j < p.getCantidadPrendas(); j++) {
                if (sistema.getInventario().buscarTela(p.getPrenda(j).getTelaPrincipal().getTipo(), base[i]) == null) {
                    enTodas = false;
                    break;
                }
            }
            if (enTodas) {
                cboColorPaq.addItem(base[i]);
            }
        }
    }

    private void actualizarCapacidad() {
        LocalDate fecha = Fechas.parsear(txtFechaEntrega.getText());
        if (fecha == null || !fecha.isAfter(LocalDate.now())) {
            lblCapacidad.setText("Ingrese una fecha futura válida");
            return;
        }
        int dias = Fechas.diasHabiles(LocalDate.now(), fecha);
        int disponible = sistema.getPedidos().capacidadDisponible(LocalDate.now(), fecha, null);
        lblCapacidad.setText(dias + " días hábiles, " + Math.max(disponible, 0) + " prendas disponibles");
    }

    private void agregarPrenda() {
        try {
            ModeloPrenda m = (ModeloPrenda) cboModelo.getSelectedItem();
            String color = (String) cboColor.getSelectedItem();
            int cant = leerEntero(txtCantidad, "Cantidad");
            if (m == null || color == null) {
                error("Seleccione el modelo y el color.");
                return;
            }
            if (cant <= 0) {
                error("La cantidad debe ser mayor a cero.");
                return;
            }
            if (!pedido.agregarDetalle(new DetallePedido(m, color, (Talla) cboTalla.getSelectedItem(), cant))) {
                error("Se alcanzó el máximo de líneas del pedido.");
            }
            cargarItems();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void agregarServicio() {
        ServicioAcabado s = (ServicioAcabado) cboServicio.getSelectedItem();
        if (s == null) {
            return;
        }
        if (!pedido.agregarServicio(new DetalleServicio(s))) {
            error("El servicio ya fue agregado al pedido.");
        }
        cargarItems();
    }

    private void agregarPaquete() {
        try {
            PaquetePromocional p = (PaquetePromocional) cboPaquete.getSelectedItem();
            String color = (String) cboColorPaq.getSelectedItem();
            int cant = leerEntero(txtCantPaq, "Cantidad de paquetes");
            if (p == null || color == null) {
                error("Seleccione el paquete y un color disponible para todas sus prendas.");
                return;
            }
            if (cant <= 0) {
                error("La cantidad debe ser mayor a cero.");
                return;
            }
            pedido.agregarPaquete(new DetallePaquete(p, (Talla) cboTallaPaq.getSelectedItem(), color, cant));
            cargarItems();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void quitarItem() {
        int fila = tablaItems.getSelectedRow();
        if (fila < 0) {
            error("Seleccione un ítem de la tabla.");
            return;
        }
        // las filas se muestran en orden: prendas, servicios, paquetes
        int nDet = pedido.getCantidadDetalles();
        int nServ = pedido.getCantidadServicios();
        if (fila < nDet) {
            pedido.quitarDetalle(fila);
        } else if (fila < nDet + nServ) {
            pedido.quitarServicio(fila - nDet);
        } else {
            pedido.quitarPaquete(fila - nDet - nServ);
        }
        cargarItems();
    }

    private void cargarItems() {
        modeloItems.setRowCount(0);
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            modeloItems.addRow(new Object[]{"Prenda", d.getDescripcion(), d.getCantidad(),
                fmt(d.getPrecioUnitario()), fmt(d.getSubtotal())});
        }
        int sueltas = pedido.getTotalPrendasSueltas();
        for (int i = 0; i < pedido.getCantidadServicios(); i++) {
            DetalleServicio s = pedido.getServicio(i);
            modeloItems.addRow(new Object[]{"Servicio", s.getServicio().getNombre(), sueltas,
                fmt(s.getPrecioPorPrenda()), fmt(s.getSubtotal(sueltas))});
        }
        for (int i = 0; i < pedido.getCantidadPaquetes(); i++) {
            DetallePaquete p = pedido.getPaquete(i);
            modeloItems.addRow(new Object[]{"Paquete", p.getDescripcion() + " (" + p.getTotalPrendas() + " prendas)",
                p.getCantidad(), fmt(p.getPrecioPaquete()), fmt(p.getSubtotal())});
        }
        actualizarResumen();
    }

    private void actualizarResumen() {
        Cliente c = (Cliente) cboCliente.getSelectedItem();
        if (c == null || pedido == null) {
            lblResumen.setText("Registre clientes antes de crear pedidos.");
            return;
        }
        pedido.setCliente(c);
        lblResumen.setText(String.format("<html><b>Prendas:</b> %d (mín. %d) &nbsp; | &nbsp; <b>Importe prendas:</b> S/ %.2f"
                + " &nbsp; <b>Descuento</b> (%s): -S/ %.2f &nbsp; <b>Servicios:</b> S/ %.2f &nbsp; <b>Paquetes:</b> S/ %.2f"
                + "<br><b>Subtotal:</b> S/ %.2f &nbsp; <b>IGV 18%%:</b> S/ %.2f &nbsp; <b>TOTAL:</b> S/ %.2f"
                + " &nbsp; | &nbsp; Adelanto 50%%: S/ %.2f</html>",
                pedido.getTotalPrendas(), Pedido.MINIMO_PRENDAS, pedido.calcularSubtotalPrendas(),
                c.descripcionDescuento(), pedido.calcularDescuento(), pedido.calcularSubtotalServicios(),
                pedido.calcularSubtotalPaquetes(), pedido.calcularSubtotal(), pedido.calcularIGV(),
                pedido.calcularTotal(), pedido.getMontoAdelantoRequerido()));
    }

    private void registrar() {
        if (pedido.getEjecutivo() == null) {
            error("Solo un Ejecutivo de Ventas puede registrar pedidos.");
            return;
        }
        pedido.setCliente((Cliente) cboCliente.getSelectedItem());
        pedido.setFechaEntrega(Fechas.parsear(txtFechaEntrega.getText()));
        String error = sistema.getPedidos().registrar(pedido);
        if (error != null) {
            error("Pedido rechazado:\n" + error);
            return;
        }
        info("Pedido " + pedido.getNumeroTexto() + " registrado en estado «Registrado».\n"
                + String.format("Total: S/ %.2f   |   Adelanto requerido (50%%): S/ %.2f",
                        pedido.calcularTotal(), pedido.getMontoAdelantoRequerido())
                + "\nRegistre el adelanto en «Pedidos y Cobros» para confirmarlo.");
        nuevoPedido();
    }
}
