package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.gestor.GestorReportes;
import textil.gestor.TablaReporte;
import textil.util.Fechas;

/**
 * RF08 - Reportes gerenciales visualizados en tablas con totales.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class ReportesFrame extends VentanaBase {

    private final JTextField txtDesde = new JTextField(10);
    private final JTextField txtHasta = new JTextField(10);

    private final PanelReporte repProduccion = new PanelReporte("Producción por modelo, talla y color");
    private final PanelReporte repConsumo = new PanelReporte("Consumo de tela, merma y prendas defectuosas por pedido");
    private final PanelReporte repStock = new PanelReporte("Telas e insumos por debajo del stock mínimo (actual)");
    private final PanelReporte repEjecutivos = new PanelReporte("Pedidos vendidos por Ejecutivo de Ventas");
    private final PanelReporte repJefes = new PanelReporte("Pedidos entregados a tiempo por Jefe de Producción");
    private final PanelReporte repIngresos = new PanelReporte("Ingresos y margen (pedidos entregados en el rango)");

    public ReportesFrame() {
        super("Reportes Gerenciales", 1100, 680);
        add(titulo("Reportes Gerenciales"), BorderLayout.NORTH);

        txtDesde.setText(Fechas.formatear(LocalDate.now().minusDays(60)));
        txtHasta.setText(Fechas.formatear(LocalDate.now().plusDays(30)));
        JPanel rango = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rango.setBorder(BorderFactory.createTitledBorder("Rango de fechas (dd/mm/aaaa)"));
        JButton btnGenerar = boton("Generar reportes");
        rango.add(new JLabel("Desde:"));
        rango.add(txtDesde);
        rango.add(new JLabel("Hasta:"));
        rango.add(txtHasta);
        rango.add(btnGenerar);
        rango.add(new JLabel("  (producción, consumo y ventas usan la fecha de registro; entregas e ingresos la fecha de entrega real)"));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Producción", repProduccion);
        tabs.addTab("Consumo de tela y stock", split(repConsumo, repStock));
        tabs.addTab("Productividad del personal", split(repEjecutivos, repJefes));
        tabs.addTab("Ingresos y margen", repIngresos);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(rango, BorderLayout.NORTH);
        centro.add(tabs, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        btnGenerar.addActionListener(e -> generar());
        generar();
    }

    private static JSplitPane split(JPanel arriba, JPanel abajo) {
        JSplitPane s = new JSplitPane(JSplitPane.VERTICAL_SPLIT, arriba, abajo);
        s.setResizeWeight(0.55);
        return s;
    }

    private void generar() {
        LocalDate desde = Fechas.parsear(txtDesde.getText());
        LocalDate hasta = Fechas.parsear(txtHasta.getText());
        if (desde == null || hasta == null) {
            error("Ingrese fechas válidas con el formato dd/mm/aaaa.");
            return;
        }
        if (desde.isAfter(hasta)) {
            error("La fecha 'Desde' no puede ser posterior a la fecha 'Hasta'.");
            return;
        }
        GestorReportes g = sistema.getReportes();
        repProduccion.mostrar(g.reporteProduccion(desde, hasta));
        repConsumo.mostrar(g.reporteConsumoTela(desde, hasta));
        repStock.mostrar(g.reporteStockMinimo());
        repEjecutivos.mostrar(g.reporteVentasPorEjecutivo(desde, hasta));
        repJefes.mostrar(g.reporteEntregasPorJefe(desde, hasta));
        repIngresos.mostrar(g.reporteIngresosMargen(desde, hasta));
    }

    /** Panel reutilizable: título, tabla y resumen de totales. */
    private static class PanelReporte extends JPanel {

        private final JTable tabla = new JTable();
        private final JLabel lblResumen = new JLabel(" ");

        PanelReporte(String titulo) {
            super(new BorderLayout());
            setBorder(BorderFactory.createTitledBorder(titulo));
            tabla.setRowHeight(22);
            tabla.getTableHeader().setReorderingAllowed(false);
            lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD));
            add(scroll(tabla), BorderLayout.CENTER);
            add(lblResumen, BorderLayout.SOUTH);
        }

        void mostrar(TablaReporte r) {
            DefaultTableModel m = modeloTabla(r.getColumnas());
            Object[][] filas = r.getFilas();
            for (int i = 0; i < filas.length; i++) {
                m.addRow(filas[i]);
            }
            tabla.setModel(m);
            lblResumen.setText(r.getResumen());
        }
    }
}
