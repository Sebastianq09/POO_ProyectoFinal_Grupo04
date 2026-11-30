package textil.vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import textil.gestor.RequerimientoMateriales;
import textil.gestor.Sistema;
import textil.modelo.CambioEstado;
import textil.modelo.DetallePaquete;
import textil.modelo.DetallePedido;
import textil.modelo.Pedido;
import textil.modelo.Talla;
import textil.util.Fechas;

/**
 * Muestra el detalle completo de un pedido, los materiales que requiere
 * y el historial de cambios de estado (RF06).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class DetallePedidoDialog extends JDialog {

    public DetallePedidoDialog(Window owner, Pedido p) {
        super(owner, "Detalle del pedido " + p.getNumeroTexto(), ModalityType.APPLICATION_MODAL);
        setSize(820, 620);
        setLocationRelativeTo(owner);

        JTextArea area = new JTextArea(generarTexto(p));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setCaretPosition(0);
        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel sur = new JPanel();
        sur.add(cerrar);
        add(sur, BorderLayout.SOUTH);
    }

    public static String generarTexto(Pedido p) {
        StringBuilder sb = new StringBuilder();
        String linea = "------------------------------------------------------------------------------------\n";
        sb.append("PEDIDO ").append(p.getNumeroTexto()).append("    Estado actual: ").append(p.getEstado()).append("\n");
        sb.append(linea);
        sb.append("Cliente          : ").append(p.getCliente().getNombre()).append(" (")
                .append(p.getCliente().getTipo()).append(", ").append(p.getCliente().getDocumento()).append(")\n");
        sb.append("Ejecutivo        : ").append(p.getEjecutivo() == null ? "-" : p.getEjecutivo().getNombreCompleto()).append("\n");
        sb.append("Jefe producción  : ").append(p.getJefeProduccion() == null ? "-" : p.getJefeProduccion().getNombreCompleto()).append("\n");
        sb.append("Fecha registro   : ").append(Fechas.formatear(p.getFechaRegistro())).append("\n");
        sb.append("Fecha entrega    : ").append(Fechas.formatear(p.getFechaEntrega()));
        if (p.getFechaEntregaReal() != null) {
            sb.append("   (entregado el ").append(Fechas.formatear(p.getFechaEntregaReal()))
                    .append(p.entregadoATiempo() ? ", a tiempo)" : ", con retraso)");
        }
        sb.append("\n");
        sb.append(linea).append("DETALLE\n");
        for (int i = 0; i < p.getCantidadDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            sb.append(String.format("  %-48s %5d x S/ %7.2f = S/ %10.2f%n", d.getDescripcion(), d.getCantidad(),
                    d.getPrecioUnitario(), d.getSubtotal()));
        }
        int sueltas = p.getTotalPrendasSueltas();
        for (int i = 0; i < p.getCantidadServicios(); i++) {
            sb.append(String.format("  %-48s %5d x S/ %7.2f = S/ %10.2f%n", "Servicio: " + p.getServicio(i).getServicio().getNombre(),
                    sueltas, p.getServicio(i).getPrecioPorPrenda(), p.getServicio(i).getSubtotal(sueltas)));
        }
        for (int i = 0; i < p.getCantidadPaquetes(); i++) {
            DetallePaquete d = p.getPaquete(i);
            sb.append(String.format("  %-48s %5d x S/ %7.2f = S/ %10.2f%n", "Paquete: " + d.getDescripcion(),
                    d.getCantidad(), d.getPrecioPaquete(), d.getSubtotal()));
            sb.append("      contiene: ").append(d.getPaquete().getContenido()).append("\n");
        }
        sb.append(String.format("%nTotal prendas: %d   Descuento: S/ %.2f   Subtotal: S/ %.2f   IGV: S/ %.2f   TOTAL: S/ %.2f%n",
                p.getTotalPrendas(), p.calcularDescuento(), p.calcularSubtotal(), p.calcularIGV(), p.calcularTotal()));
        sb.append(String.format("Adelanto: S/ %.2f (%s)   Saldo: S/ %.2f%n", p.getAdelanto(), p.getEstadoAdelanto(), p.getSaldo()));

        sb.append(linea).append("MATERIALES (consumo x cantidad + 5% merma)\n");
        RequerimientoMateriales req = Sistema.getInstancia().getPedidos().calcularRequerimiento(p);
        for (int i = 0; i < req.getCantidadTelas(); i++) {
            sb.append(String.format("  %-50s %10.2f m%n", req.getTela(i).getDescripcion(), req.getMetros(i)));
        }
        for (int i = 0; i < req.getCantidadInsumos(); i++) {
            sb.append(String.format("  %-50s %10d %s%n", req.getInsumo(i).getNombre(), req.getCantidadInsumo(i),
                    req.getInsumo(i).getUnidad()));
        }
        if (p.getMetrosConsumidos() > 0) {
            sb.append(String.format("  Tela descontada en el corte: %.2f m (merma %.2f m)%n", p.getMetrosConsumidos(),
                    p.getMetrosMerma()));
        }
        if (p.getDefectuososTotales() > 0) {
            sb.append(linea).append("CONTROL DE CALIDAD\n");
            for (Talla t : Talla.values()) {
                if (p.getDefectuososTotales(t) > 0) {
                    sb.append(String.format("  Talla %-3s defectuosas: %d (pendientes de reconfección: %d)%n", t,
                            p.getDefectuososTotales(t), p.getDefectuososPendientes(t)));
                }
            }
        }
        sb.append(linea).append("HISTORIAL DE ESTADOS\n");
        for (int i = 0; i < p.getCantidadHistorial(); i++) {
            CambioEstado c = p.getCambio(i);
            sb.append(String.format("  %s  %-22s -> %-22s  %s%n      %s%n", Fechas.formatear(c.getFechaHora()),
                    c.getEstadoAnterior() == null ? "-" : c.getEstadoAnterior().toString(), c.getEstadoNuevo(),
                    c.getResponsable(), c.getObservacion()));
        }
        if (p.getComprobante() != null) {
            sb.append(linea).append("COMPROBANTE\n").append(p.getComprobante().generarTexto());
        }
        return sb.toString();
    }
}
