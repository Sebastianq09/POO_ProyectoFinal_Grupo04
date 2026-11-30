package textil.vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import textil.modelo.EstadoPedido;
import textil.modelo.JefeProduccion;
import textil.modelo.Pedido;
import textil.modelo.Talla;
import textil.util.Fechas;

/**
 * RF06 - Avance de producción y control de calidad (Jefe de Producción).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class ProduccionFrame extends VentanaBase {

    private final DefaultTableModel modelo = modeloTabla(new String[]{"N°", "Cliente", "Entrega", "Prendas",
        "Acabado", "Defectuosas pend.", "Estado", "Siguiente paso"});
    private final JTable tabla = crearTabla(modelo);
    private Pedido[] mostrados = new Pedido[0];

    public ProduccionFrame() {
        super("Avance de Producción", 1100, 560);
        add(titulo("Avance de Producción y Control de Calidad"), BorderLayout.NORTH);

        JButton btnCorte = boton("1. Iniciar corte");
        JButton btnConfeccion = boton("2. Iniciar confección");
        JButton btnFinConfeccion = boton("3. Terminar confección");
        JButton btnFinAcabado = boton("4. Terminar acabado");
        JButton btnCalidad = boton("5. Control de calidad");
        JButton btnReconfeccion = boton("Reconfeccionar defectuosas");
        JButton btnDetalle = boton("Ver detalle");
        JButton btnActualizar = boton("Actualizar");
        JPanel botones = new JPanel(new GridLayout(2, 4, 5, 5));
        botones.add(btnCorte);
        botones.add(btnConfeccion);
        botones.add(btnFinConfeccion);
        botones.add(btnFinAcabado);
        botones.add(btnCalidad);
        botones.add(btnReconfeccion);
        botones.add(btnDetalle);
        botones.add(btnActualizar);

        add(scroll(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        btnCorte.addActionListener(e -> accion("corte"));
        btnConfeccion.addActionListener(e -> accion("confeccion"));
        btnFinConfeccion.addActionListener(e -> accion("finConfeccion"));
        btnFinAcabado.addActionListener(e -> accion("finAcabado"));
        btnCalidad.addActionListener(e -> controlCalidad());
        btnReconfeccion.addActionListener(e -> accion("reconfeccion"));
        btnDetalle.addActionListener(e -> {
            Pedido p = seleccionado();
            if (p != null) {
                new DetallePedidoDialog(this, p).setVisible(true);
            }
        });
        btnActualizar.addActionListener(e -> cargarTabla());
        cargarTabla();
    }

    private JefeProduccion jefe() {
        return sistema.getUsuarioActual() instanceof JefeProduccion ? (JefeProduccion) sistema.getUsuarioActual() : null;
    }

    private Pedido seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            error("Seleccione un pedido de la tabla.");
            return null;
        }
        return mostrados[fila];
    }

    private void accion(String tipo) {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        JefeProduccion j = jefe();
        if (j == null) {
            error("Solo un Jefe de Producción puede registrar el avance.");
            return;
        }
        String resultado;
        String exito;
        switch (tipo) {
            case "corte":
                if (!confirmar("Se descontarán la tela (con 5% de merma) y los insumos del inventario. ¿Continuar?")) {
                    return;
                }
                resultado = sistema.getPedidos().iniciarCorte(p, j);
                exito = String.format("Corte iniciado. Tela descontada: %.2f m (merma %.2f m).",
                        p.getMetrosConsumidos(), p.getMetrosMerma());
                break;
            case "confeccion":
                resultado = sistema.getPedidos().iniciarConfeccion(p, j);
                exito = "El pedido pasó a «En Confección».";
                break;
            case "finConfeccion":
                resultado = sistema.getPedidos().terminarConfeccion(p, j);
                exito = "Confección terminada. Estado actual: «" + p.getEstado() + "».";
                break;
            case "finAcabado":
                resultado = sistema.getPedidos().terminarAcabado(p, j);
                exito = "Acabado terminado. El pedido pasó a control de calidad.";
                break;
            default:
                resultado = sistema.getPedidos().reconfeccionarDefectuosos(p, j);
                exito = "Prendas defectuosas reconfeccionadas. Vuelva a registrar el control de calidad.";
                break;
        }
        cargarTabla();
        if (resultado != null) {
            error(resultado);
        } else {
            // el mensaje de éxito se arma después de la operación para mostrar los datos actualizados
            if (tipo.equals("corte")) {
                exito = String.format("Corte iniciado. Tela descontada: %.2f m (merma %.2f m).",
                        p.getMetrosConsumidos(), p.getMetrosMerma());
            } else if (tipo.equals("finConfeccion")) {
                exito = "Confección terminada. Estado actual: «" + p.getEstado() + "».";
            }
            info(exito);
        }
    }

    private void controlCalidad() {
        Pedido p = seleccionado();
        if (p == null) {
            return;
        }
        if (jefe() == null) {
            error("Solo un Jefe de Producción puede registrar el control de calidad.");
            return;
        }
        if (p.getEstado() != EstadoPedido.CONTROL_CALIDAD) {
            error("El pedido debe estar «En Control de Calidad» (estado actual: «" + p.getEstado() + "»).");
            return;
        }
        JPanel panel = new JPanel(new GridLayout(Talla.values().length + 1, 3, 5, 5));
        panel.add(new JLabel("Talla"));
        panel.add(new JLabel("Prendas"));
        panel.add(new JLabel("Defectuosas"));
        JSpinner[] spinners = new JSpinner[Talla.values().length];
        for (int i = 0; i < spinners.length; i++) {
            Talla t = Talla.values()[i];
            int max = p.getPrendasPorTalla(t);
            spinners[i] = new JSpinner(new SpinnerNumberModel(0, 0, Math.max(max, 0), 1));
            spinners[i].setEnabled(max > 0);
            panel.add(new JLabel(t.toString()));
            panel.add(new JLabel(String.valueOf(max)));
            panel.add(spinners[i]);
        }
        int op = JOptionPane.showConfirmDialog(this, new Object[]{
            "Registre las prendas defectuosas por talla (0 en todas = todas aprobadas):", panel},
                "Control de calidad - " + p.getNumeroTexto(), JOptionPane.OK_CANCEL_OPTION);
        if (op != JOptionPane.OK_OPTION) {
            return;
        }
        int[] def = new int[spinners.length];
        for (int i = 0; i < def.length; i++) {
            def[i] = (Integer) spinners[i].getValue();
        }
        String error = sistema.getPedidos().registrarControlCalidad(p, def, jefe());
        cargarTabla();
        if (error != null) {
            error(error);
        } else if (p.getEstado() == EstadoPedido.LISTO_DESPACHO) {
            info("Todas las prendas aprobadas. El pedido pasó a «Listo para Despacho».");
        } else {
            info("Se registraron " + p.getDefectuososPendientes()
                    + " prendas defectuosas. Deben volver a confeccionarse.");
        }
    }

    private String siguientePaso(Pedido p) {
        switch (p.getEstado()) {
            case CONFIRMADO:
                return "Iniciar corte";
            case EN_CORTE:
                return "Iniciar confección";
            case EN_CONFECCION:
                return "Terminar confección";
            case EN_ACABADO:
                return "Terminar acabado";
            case CONTROL_CALIDAD:
                return p.getDefectuososPendientes() > 0 ? "Reconfeccionar defectuosas" : "Control de calidad";
            case LISTO_DESPACHO:
                return "Esperando despacho (Ventas)";
            default:
                return "";
        }
    }

    private void cargarTabla() {
        Pedido[] todos = sistema.getPedidos().listar();
        Pedido[] temp = new Pedido[todos.length];
        int n = 0;
        for (int i = 0; i < todos.length; i++) {
            EstadoPedido e = todos[i].getEstado();
            if (e != EstadoPedido.REGISTRADO && !e.esFinal()) {
                temp[n++] = todos[i];
            }
        }
        mostrados = java.util.Arrays.copyOf(temp, n);
        modelo.setRowCount(0);
        for (int i = 0; i < n; i++) {
            Pedido p = mostrados[i];
            modelo.addRow(new Object[]{p.getNumeroTexto(), p.getCliente().getNombre(),
                Fechas.formatear(p.getFechaEntrega()), p.getTotalPrendas(), p.requiereEtapaAcabado() ? "Sí" : "No",
                p.getDefectuososPendientes(), p.getEstado(), siguientePaso(p)});
        }
    }
}
