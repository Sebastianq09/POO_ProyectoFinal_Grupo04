package textil.vista;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Comprobante;
import textil.util.Fechas;

/**
 * RF07 - Consulta de comprobantes emitidos.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class ComprobantesFrame extends VentanaBase {

    private final DefaultTableModel modelo = modeloTabla(new String[]{"Número", "Tipo", "Fecha", "Documento",
        "Cliente", "Pedido", "Total (S/)", "Saldo cobrado (S/)"});
    private final JTable tabla = crearTabla(modelo);
    private final JTextArea area = new JTextArea();
    private Comprobante[] lista;

    public ComprobantesFrame() {
        super("Comprobantes Emitidos", 1000, 650);
        add(titulo("Comprobantes Emitidos"), BorderLayout.NORTH);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll(tabla), scroll(area));
        split.setDividerLocation(220);
        add(split, BorderLayout.CENTER);

        lista = sistema.getComprobantes().listar();
        for (int i = 0; i < lista.length; i++) {
            Comprobante c = lista[i];
            modelo.addRow(new Object[]{c.getNumeroCompleto(), c.getTipo(), Fechas.formatear(c.getFecha()),
                c.getDocumentoCliente(), c.getNombreCliente(), c.getPedido().getNumeroTexto(),
                fmt(c.calcularTotal()), fmt(c.getSaldoAPagar())});
        }
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                area.setText(lista[fila].generarTexto());
                area.setCaretPosition(0);
            }
        });
    }
}
