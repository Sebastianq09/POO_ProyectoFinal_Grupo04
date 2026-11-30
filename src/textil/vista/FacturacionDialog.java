package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import textil.gestor.Sistema;
import textil.modelo.Boleta;
import textil.modelo.Comprobante;
import textil.modelo.Factura;
import textil.modelo.Pedido;

/**
 * RF07 - Facturación automática al momento del despacho.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class FacturacionDialog extends JDialog {

    private final Pedido pedido;
    private final JRadioButton rbBoleta = new JRadioButton("Boleta", true);
    private final JRadioButton rbFactura = new JRadioButton("Factura");
    private final JLabel lblDoc = new JLabel("DNI / RUC:");
    private final JTextField txtDoc = new JTextField(14);
    private final JLabel lblNombre = new JLabel("Nombre:");
    private final JTextField txtNombre = new JTextField(30);
    private final JTextArea area = new JTextArea();

    public FacturacionDialog(java.awt.Window owner, Pedido pedido) {
        super(owner, "Despacho y facturación - " + pedido.getNumeroTexto(), ModalityType.APPLICATION_MODAL);
        this.pedido = pedido;
        setSize(940, 640);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(5, 5));

        ButtonGroup g = new ButtonGroup();
        g.add(rbBoleta);
        g.add(rbFactura);
        if (pedido.getCliente().tieneRuc()) {
            rbFactura.setSelected(true);
        }
        txtDoc.setText(pedido.getCliente().getDocumento());
        txtNombre.setText(pedido.getCliente().getNombre());

        JPanel datos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datos.setBorder(BorderFactory.createTitledBorder("Tipo de comprobante y datos del adquiriente"));
        datos.add(rbBoleta);
        datos.add(rbFactura);
        datos.add(lblDoc);
        datos.add(txtDoc);
        datos.add(lblNombre);
        datos.add(txtNombre);
        add(datos, BorderLayout.NORTH);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton btnVista = new JButton("Actualizar vista previa");
        JButton btnEmitir = new JButton("Emitir comprobante y despachar");
        JButton btnCerrar = new JButton("Cerrar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnVista);
        botones.add(btnEmitir);
        botones.add(btnCerrar);
        add(botones, BorderLayout.SOUTH);

        rbBoleta.addActionListener(e -> actualizarEtiquetas());
        rbFactura.addActionListener(e -> actualizarEtiquetas());
        btnVista.addActionListener(e -> vistaPrevia());
        btnEmitir.addActionListener(e -> emitir());
        btnCerrar.addActionListener(e -> dispose());
        actualizarEtiquetas();
    }

    private void actualizarEtiquetas() {
        if (rbFactura.isSelected()) {
            lblDoc.setText("RUC:");
            lblNombre.setText("Razón social:");
        } else {
            lblDoc.setText("DNI / RUC:");
            lblNombre.setText("Nombre:");
        }
        vistaPrevia();
    }

    /** Crea el objeto de la subclase de comprobante elegida. */
    private Comprobante crearComprobante() {
        String doc = txtDoc.getText().trim();
        String nombre = txtNombre.getText().trim();
        return rbFactura.isSelected() ? new Factura(pedido, doc, nombre) : new Boleta(pedido, doc, nombre);
    }

    private void vistaPrevia() {
        area.setText("VISTA PREVIA (el número se asigna al emitir)\n\n" + crearComprobante().generarTexto());
        area.setCaretPosition(0);
    }

    private void emitir() {
        Comprobante c = crearComprobante();
        String error = Sistema.getInstancia().getPedidos().despachar(pedido, c,
                Sistema.getInstancia().getUsuarioActual());
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        area.setText(c.generarTexto());
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, c.getTipo() + " " + c.getNumeroCompleto() + " emitida.\nEl pedido "
                + pedido.getNumeroTexto() + " pasó a «Entregado».\nSaldo a cobrar: S/ "
                + String.format("%.2f", c.getSaldoAPagar()), "Comprobante emitido", JOptionPane.INFORMATION_MESSAGE);
    }
}
