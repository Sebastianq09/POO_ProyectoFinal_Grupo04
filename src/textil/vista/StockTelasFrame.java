package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Tela;

/**
 * RF10 - Consulta del stock de telas por tipo y color antes de registrar un pedido.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class StockTelasFrame extends VentanaBase {

    private static final String TODOS = "(Todos)";
    private final JComboBox<String> cboTipo = new JComboBox<>();
    private final JComboBox<String> cboColor = new JComboBox<>();
    private final DefaultTableModel modelo = modeloTabla(new String[]{"Código", "Tipo", "Color", "Stock (m)",
        "Reservado por pedidos (m)", "Disponible (m)", "Costo/m (S/)", "Estado"});
    private final JTable tabla = crearTabla(modelo);
    private final JLabel lblTotal = new JLabel(" ");

    public StockTelasFrame() {
        super("Stock de Telas", 950, 450);
        add(titulo("Consulta de Stock de Telas"), BorderLayout.NORTH);

        cboTipo.addItem(TODOS);
        String[] tipos = sistema.getInventario().listarTiposTela();
        for (int i = 0; i < tipos.length; i++) {
            cboTipo.addItem(tipos[i]);
        }
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnActualizar = boton("Actualizar");
        filtros.add(new JLabel("Tipo:"));
        filtros.add(cboTipo);
        filtros.add(new JLabel("Color:"));
        filtros.add(cboColor);
        filtros.add(btnActualizar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(filtros, BorderLayout.NORTH);
        centro.add(scroll(tabla), BorderLayout.CENTER);
        centro.add(lblTotal, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        cboTipo.addActionListener(e -> {
            cargarColores();
            cargar();
        });
        cboColor.addActionListener(e -> cargar());
        btnActualizar.addActionListener(e -> cargar());
        cargarColores();
        cargar();
    }

    private void cargarColores() {
        String tipo = (String) cboTipo.getSelectedItem();
        String[] colores = sistema.getInventario().listarColores(TODOS.equals(tipo) ? null : tipo);
        cboColor.removeAllItems();
        cboColor.addItem(TODOS);
        for (int i = 0; i < colores.length; i++) {
            cboColor.addItem(colores[i]);
        }
    }

    private void cargar() {
        String tipo = (String) cboTipo.getSelectedItem();
        String color = (String) cboColor.getSelectedItem();
        modelo.setRowCount(0);
        double totalDisponible = 0;
        Tela[] telas = sistema.getInventario().listarTelas();
        for (int i = 0; i < telas.length; i++) {
            Tela t = telas[i];
            if (tipo != null && !TODOS.equals(tipo) && !t.getTipo().equalsIgnoreCase(tipo)) {
                continue;
            }
            if (color != null && !TODOS.equals(color) && !t.getColor().equalsIgnoreCase(color)) {
                continue;
            }
            double reservado = sistema.getPedidos().telaReservada(t);
            double disponible = t.getMetrosStock() - reservado;
            totalDisponible += Math.max(disponible, 0);
            modelo.addRow(new Object[]{t.getCodigo(), t.getTipo(), t.getColor(), fmt(t.getMetrosStock()),
                fmt(reservado), fmt(disponible), fmt(t.getCostoMetro()),
                t.bajoStockMinimo() ? "BAJO MÍNIMO" : "OK"});
        }
        lblTotal.setText("Telas mostradas: " + modelo.getRowCount() + "   |   Metros disponibles: " + fmt(totalDisponible)
                + "   (reservado = tela de pedidos Registrados/Confirmados que aún no pasan a corte)");
    }
}
