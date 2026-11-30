package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import textil.modelo.EstadoPedido;
import textil.modelo.Pedido;
import textil.util.Fechas;

/**
 * RF06/RF07 - Pedidos y cobros (Ejecutivo de Ventas): adelanto, cancelación,
 * despacho y facturación.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class PedidosFrame extends VentanaBase {

    private final JComboBox<Object> cboFiltro = new JComboBox<>();
    private final DefaultTableModel modelo = modeloTabla(new String[]{"N°", "Cliente", "Tipo", "Registro", "Entrega",
        "Prendas", "Total (S/)", "Adelanto (S/)", "Estado adelanto", "Saldo (S/)", "Estado"});
    private final JTable tabla = crearTabla(modelo);
    private Pedido[] mostrados = new Pedido[0];

    public PedidosFrame() {
        super("Pedidos y Cobros", 1150, 560);
        add(titulo("Pedidos y Cobros"), BorderLayout.NORTH);

        cboFiltro.addItem("Todos");
        for (EstadoPedido e : EstadoPedido.values()) {
            cboFiltro.addItem(e);
        }
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnActualizar = boton("Actualizar");
        filtro.add(new JLabel("Filtrar por estado:"));
        filtro.add(cboFiltro);
        filtro.add(btnActualizar);

        JButton btnDetalle = boton("Ver detalle e historial");
        JButton btnAdelanto = boton("Registrar adelanto 50% (Confirmar)");
        JButton btnDespachar = boton("Despachar y facturar");
        JButton btnCancelar = boton("Cancelar pedido");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnDetalle);
        botones.add(btnAdelanto);
        botones.add(btnDespachar);
        botones.add(btnCancelar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(filtro, BorderLayout.NORTH);
        centro.add(scroll(tabla), BorderLayout.CENTER);
        centro.add(botones, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        cboFiltro.addActionListener(e -> cargarTabla());
        btnActualizar.addActionListener(e -> cargarTabla());
        btnDetalle.addActionListener(e -> verDetalle());
        btnAdelanto.addActionListener(e -> registrarAdelanto());
        btnDespachar.addActionListener(e -> despachar());
        btnCancelar.addActionListener(e -> cancelar());
        cargarTabla();
    }

    private Pedido seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            error("Seleccione un pedido de la tabla.");
            return null;
        }
        return mostrados[fila];
    }

    private void verDetalle() {
        Pedido p = seleccionado();
        if (p != null) {
            new DetallePedidoDialog(this, p).setVisible(true);
        }
    }

    private void registrarAdelanto() {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        if (p.getEstado() != EstadoPedido.REGISTRADO) {
            error("Solo se registra el adelanto de pedidos en estado «Registrado».");
            return;
        }
        String valor = JOptionPane.showInputDialog(this, String.format(
                "Pedido %s - Total S/ %.2f%nMonto del adelanto (mínimo 50%%):", p.getNumeroTexto(), p.calcularTotal()),
                fmt(p.getMontoAdelantoRequerido()));
        if (valor == null) {
            return;
        }
        double monto;
        try {
            monto = Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            error("Ingrese un monto válido.");
            return;
        }
        String error = sistema.getPedidos().confirmar(p, monto, sistema.getUsuarioActual());
        cargarTabla();
        resultado(error, "Adelanto registrado. El pedido " + p.getNumeroTexto() + " pasó a «Confirmado».");
    }

    private void despachar() {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        if (p.getEstado() != EstadoPedido.LISTO_DESPACHO) {
            error("Solo se pueden despachar pedidos en estado «Listo para Despacho».");
            return;
        }
        FacturacionDialog d = new FacturacionDialog(this, p);
        d.setVisible(true);
        cargarTabla();
    }

    private void cancelar() {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        if (p.getEstado().esFinal()) {
            error("El pedido está " + p.getEstado() + " y ya no puede modificarse.");
            return;
        }
        boolean antes = p.getEstado() == EstadoPedido.REGISTRADO || p.getEstado() == EstadoPedido.CONFIRMADO;
        String aviso = Pedido.ADELANTO_PAGADO.equals(p.getEstadoAdelanto())
                ? (antes ? "Se DEVOLVERÁ el adelanto de S/ " + fmt(p.getAdelanto()) + "."
                        : "El pedido ya pasó por corte: el adelanto de S/ " + fmt(p.getAdelanto()) + " quedará RETENIDO.")
                : "El pedido no tiene adelanto pagado.";
        String motivo = JOptionPane.showInputDialog(this, "¿Cancelar el pedido " + p.getNumeroTexto() + "?\n" + aviso
                + "\n\nMotivo de la cancelación:");
        if (motivo == null) {
            return;
        }
        String error = sistema.getPedidos().cancelar(p, sistema.getUsuarioActual(), motivo);
        cargarTabla();
        resultado(error, "Pedido " + p.getNumeroTexto() + " cancelado. " + aviso);
    }

    private void cargarTabla() {
        Object filtro = cboFiltro.getSelectedItem();
        mostrados = filtro instanceof EstadoPedido
                ? sistema.getPedidos().listarPorEstado((EstadoPedido) filtro)
                : sistema.getPedidos().listar();
        modelo.setRowCount(0);
        for (int i = 0; i < mostrados.length; i++) {
            Pedido p = mostrados[i];
            modelo.addRow(new Object[]{p.getNumeroTexto(), p.getCliente().getNombre(), p.getCliente().getTipo(),
                Fechas.formatear(p.getFechaRegistro()), Fechas.formatear(p.getFechaEntrega()), p.getTotalPrendas(),
                fmt(p.calcularTotal()), fmt(p.getAdelanto()), p.getEstadoAdelanto(), fmt(p.getSaldo()), p.getEstado()});
        }
    }
}
