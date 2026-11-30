package textil.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import textil.modelo.EstadoPedido;
import textil.modelo.Pedido;
import textil.util.Fechas;

/**
 * RF10 - Tablero de pedidos activos agrupados por etapa de producción con su fecha de entrega.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class TableroFrame extends VentanaBase {

    private static final EstadoPedido[] ETAPAS = {
        EstadoPedido.REGISTRADO, EstadoPedido.CONFIRMADO, EstadoPedido.EN_CORTE, EstadoPedido.EN_CONFECCION,
        EstadoPedido.EN_ACABADO, EstadoPedido.CONTROL_CALIDAD, EstadoPedido.LISTO_DESPACHO};

    private final DefaultTableModel[] modelos = new DefaultTableModel[ETAPAS.length];
    private final JPanel[] paneles = new JPanel[ETAPAS.length];
    private final JLabel lblResumen = new JLabel(" ");

    public TableroFrame() {
        super("Tablero de Producción", 1250, 650);
        JPanel cab = new JPanel(new BorderLayout());
        cab.add(titulo("Tablero de pedidos activos por etapa"), BorderLayout.WEST);
        JButton btnActualizar = boton("Actualizar");
        cab.add(btnActualizar, BorderLayout.EAST);
        cab.add(lblResumen, BorderLayout.SOUTH);
        add(cab, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 8, 8));
        RendererAtraso renderer = new RendererAtraso();
        for (int i = 0; i < ETAPAS.length; i++) {
            modelos[i] = modeloTabla(new String[]{"N°", "Cliente", "Entrega", "Días"});
            JTable t = crearTabla(modelos[i]);
            t.setDefaultRenderer(Object.class, renderer);
            t.getColumnModel().getColumn(0).setPreferredWidth(80);
            t.getColumnModel().getColumn(1).setPreferredWidth(110);
            t.getColumnModel().getColumn(2).setPreferredWidth(80);
            t.getColumnModel().getColumn(3).setPreferredWidth(35);
            paneles[i] = new JPanel(new BorderLayout());
            paneles[i].add(scroll(t), BorderLayout.CENTER);
            grid.add(paneles[i]);
        }
        JLabel leyenda = new JLabel("<html><b>Leyenda:</b> Días = días que faltan para la entrega."
                + "<br><font color='red'>Rojo</font>: atrasado &nbsp; <font color='#C07000'>Naranja</font>: vence en 3 días o menos</html>");
        leyenda.setBorder(BorderFactory.createTitledBorder("Información"));
        grid.add(leyenda);
        add(grid, BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> cargar());
        cargar();
    }

    private void cargar() {
        LocalDate hoy = LocalDate.now();
        int activos = 0;
        int atrasados = 0;
        for (int i = 0; i < ETAPAS.length; i++) {
            Pedido[] lista = sistema.getPedidos().listarPorEstado(ETAPAS[i]);
            // ordenar por fecha de entrega (burbuja)
            for (int a = 0; a < lista.length - 1; a++) {
                for (int b = 0; b < lista.length - 1 - a; b++) {
                    if (lista[b].getFechaEntrega().isAfter(lista[b + 1].getFechaEntrega())) {
                        Pedido tmp = lista[b];
                        lista[b] = lista[b + 1];
                        lista[b + 1] = tmp;
                    }
                }
            }
            modelos[i].setRowCount(0);
            for (int j = 0; j < lista.length; j++) {
                long dias = ChronoUnit.DAYS.between(hoy, lista[j].getFechaEntrega());
                modelos[i].addRow(new Object[]{lista[j].getNumeroTexto(), lista[j].getCliente().getNombre(),
                    Fechas.formatear(lista[j].getFechaEntrega()), dias});
                if (dias < 0) {
                    atrasados++;
                }
            }
            activos += lista.length;
            paneles[i].setBorder(BorderFactory.createTitledBorder(ETAPAS[i] + " (" + lista.length + ")"));
        }
        lblResumen.setText("Pedidos activos: " + activos + "   |   Atrasados: " + atrasados
                + "   |   Capacidad de planta: " + sistema.getPedidos().getCapacidadDiaria() + " prendas/día");
    }

    /** Pinta en rojo los pedidos atrasados y en naranja los que vencen pronto. */
    private static class RendererAtraso extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            Object d = table.getModel().getValueAt(row, 3);
            long dias = d instanceof Long ? (Long) d : 99;
            if (!isSelected) {
                if (dias < 0) {
                    c.setForeground(Color.RED);
                } else if (dias <= 3) {
                    c.setForeground(new Color(192, 112, 0));
                } else {
                    c.setForeground(Color.BLACK);
                }
            }
            return c;
        }
    }
}
