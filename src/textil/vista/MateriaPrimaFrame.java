package textil.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import textil.modelo.Insumo;
import textil.modelo.Tela;

/**
 * RF04 - Gestión de telas e insumos (solo Administrador).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class MateriaPrimaFrame extends VentanaBase {

    // ---- telas
    private final JTextField txtTCodigo = new JTextField(8);
    private final JTextField txtTTipo = new JTextField(16);
    private final JTextField txtTColor = new JTextField(10);
    private final JTextField txtTMetros = new JTextField(8);
    private final JTextField txtTCosto = new JTextField(8);
    private final JTextField txtTMinimo = new JTextField(8);
    private final DefaultTableModel modeloTelas = modeloTabla(new String[]{"Código", "Tipo", "Color", "Stock (m)",
        "Reservado (m)", "Costo/m (S/)", "Stock mínimo (m)", "Estado"});
    private final JTable tablaTelas = crearTabla(modeloTelas);
    private String telaSeleccionada;

    // ---- insumos
    private final JTextField txtICodigo = new JTextField(8);
    private final JTextField txtINombre = new JTextField(18);
    private final JTextField txtIUnidad = new JTextField(6);
    private final JTextField txtIStock = new JTextField(8);
    private final JTextField txtIMinimo = new JTextField(8);
    private final JTextField txtICosto = new JTextField(8);
    private final DefaultTableModel modeloInsumos = modeloTabla(new String[]{"Código", "Nombre", "Unidad", "Stock",
        "Stock mínimo", "Costo unit. (S/)", "Estado"});
    private final JTable tablaInsumos = crearTabla(modeloInsumos);
    private String insumoSeleccionado;

    public MateriaPrimaFrame() {
        super("Telas e Insumos", 1000, 600);
        add(titulo("Gestión de Materia Prima"), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Telas", crearPanelTelas());
        tabs.addTab("Insumos / Avíos", crearPanelInsumos());
        add(tabs, BorderLayout.CENTER);
        cargarTelas();
        cargarInsumos();
    }

    // ================================================================ TELAS

    private JPanel crearPanelTelas() {
        JPanel form = panelFormulario("Datos de la tela");
        agregarCampo(form, 0, 0, "Código:", txtTCodigo);
        agregarCampo(form, 0, 1, "Tipo de tela:", txtTTipo);
        agregarCampo(form, 0, 2, "Color:", txtTColor);
        agregarCampo(form, 1, 0, "Metros en stock:", txtTMetros);
        agregarCampo(form, 1, 1, "Costo por metro (S/):", txtTCosto);
        agregarCampo(form, 1, 2, "Stock mínimo (m):", txtTMinimo);

        JButton r = boton("Registrar");
        JButton m = boton("Modificar");
        JButton e = boton("Eliminar");
        JButton l = boton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(r);
        botones.add(m);
        botones.add(e);
        botones.add(l);

        r.addActionListener(ev -> registrarTela());
        m.addActionListener(ev -> modificarTela());
        e.addActionListener(ev -> eliminarTela());
        l.addActionListener(ev -> limpiarTela());
        tablaTelas.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                seleccionarTela();
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout());
        p.add(norte, BorderLayout.NORTH);
        p.add(scroll(tablaTelas), BorderLayout.CENTER);
        return p;
    }

    private Tela leerTela() {
        return new Tela(texto(txtTCodigo), texto(txtTTipo), texto(txtTColor),
                leerDouble(txtTMetros, "Metros en stock"), leerDouble(txtTCosto, "Costo por metro"),
                leerDouble(txtTMinimo, "Stock mínimo"));
    }

    private void registrarTela() {
        try {
            if (resultado(sistema.getInventario().registrarTela(leerTela()), "Tela registrada.")) {
                cargarTelas();
                limpiarTela();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void modificarTela() {
        if (telaSeleccionada == null) {
            error("Seleccione una tela de la tabla.");
            return;
        }
        try {
            if (resultado(sistema.getInventario().modificarTela(telaSeleccionada, leerTela()), "Tela modificada.")) {
                cargarTelas();
                limpiarTela();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminarTela() {
        if (telaSeleccionada == null) {
            error("Seleccione una tela de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar la tela " + telaSeleccionada + "?")
                && resultado(sistema.getInventario().eliminarTela(telaSeleccionada), "Tela eliminada.")) {
            cargarTelas();
            limpiarTela();
        }
    }

    private void seleccionarTela() {
        int fila = tablaTelas.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Tela t = sistema.getInventario().buscarTela((String) modeloTelas.getValueAt(fila, 0));
        if (t == null) {
            return;
        }
        telaSeleccionada = t.getCodigo();
        txtTCodigo.setText(t.getCodigo());
        txtTCodigo.setEditable(false);
        txtTTipo.setText(t.getTipo());
        txtTColor.setText(t.getColor());
        txtTMetros.setText(String.valueOf(t.getMetrosStock()));
        txtTCosto.setText(String.valueOf(t.getCostoMetro()));
        txtTMinimo.setText(String.valueOf(t.getStockMinimo()));
    }

    private void limpiarTela() {
        telaSeleccionada = null;
        txtTCodigo.setEditable(true);
        txtTCodigo.setText("");
        txtTTipo.setText("");
        txtTColor.setText("");
        txtTMetros.setText("");
        txtTCosto.setText("");
        txtTMinimo.setText("");
        tablaTelas.clearSelection();
    }

    private void cargarTelas() {
        modeloTelas.setRowCount(0);
        Tela[] telas = sistema.getInventario().listarTelas();
        for (int i = 0; i < telas.length; i++) {
            Tela t = telas[i];
            modeloTelas.addRow(new Object[]{t.getCodigo(), t.getTipo(), t.getColor(), fmt(t.getMetrosStock()),
                fmt(sistema.getPedidos().telaReservada(t)), fmt(t.getCostoMetro()), fmt(t.getStockMinimo()),
                t.bajoStockMinimo() ? "BAJO MÍNIMO" : "OK"});
        }
    }

    // ================================================================ INSUMOS

    private JPanel crearPanelInsumos() {
        JPanel form = panelFormulario("Datos del insumo");
        agregarCampo(form, 0, 0, "Código:", txtICodigo);
        agregarCampo(form, 0, 1, "Nombre:", txtINombre);
        agregarCampo(form, 0, 2, "Unidad:", txtIUnidad);
        agregarCampo(form, 1, 0, "Stock:", txtIStock);
        agregarCampo(form, 1, 1, "Stock mínimo:", txtIMinimo);
        agregarCampo(form, 1, 2, "Costo unitario (S/):", txtICosto);

        JButton r = boton("Registrar");
        JButton m = boton("Modificar");
        JButton e = boton("Eliminar");
        JButton l = boton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(r);
        botones.add(m);
        botones.add(e);
        botones.add(l);

        r.addActionListener(ev -> registrarInsumo());
        m.addActionListener(ev -> modificarInsumo());
        e.addActionListener(ev -> eliminarInsumo());
        l.addActionListener(ev -> limpiarInsumo());
        tablaInsumos.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                seleccionarInsumo();
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout());
        p.add(norte, BorderLayout.NORTH);
        p.add(scroll(tablaInsumos), BorderLayout.CENTER);
        return p;
    }

    private Insumo leerInsumo() {
        return new Insumo(texto(txtICodigo), texto(txtINombre), texto(txtIUnidad),
                leerEntero(txtIStock, "Stock"), leerEntero(txtIMinimo, "Stock mínimo"),
                leerDouble(txtICosto, "Costo unitario"));
    }

    private void registrarInsumo() {
        try {
            if (resultado(sistema.getInventario().registrarInsumo(leerInsumo()), "Insumo registrado.")) {
                cargarInsumos();
                limpiarInsumo();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void modificarInsumo() {
        if (insumoSeleccionado == null) {
            error("Seleccione un insumo de la tabla.");
            return;
        }
        try {
            if (resultado(sistema.getInventario().modificarInsumo(insumoSeleccionado, leerInsumo()),
                    "Insumo modificado.")) {
                cargarInsumos();
                limpiarInsumo();
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void eliminarInsumo() {
        if (insumoSeleccionado == null) {
            error("Seleccione un insumo de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar el insumo " + insumoSeleccionado + "?")
                && resultado(sistema.getInventario().eliminarInsumo(insumoSeleccionado), "Insumo eliminado.")) {
            cargarInsumos();
            limpiarInsumo();
        }
    }

    private void seleccionarInsumo() {
        int fila = tablaInsumos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Insumo ins = sistema.getInventario().buscarInsumo((String) modeloInsumos.getValueAt(fila, 0));
        if (ins == null) {
            return;
        }
        insumoSeleccionado = ins.getCodigo();
        txtICodigo.setText(ins.getCodigo());
        txtICodigo.setEditable(false);
        txtINombre.setText(ins.getNombre());
        txtIUnidad.setText(ins.getUnidad());
        txtIStock.setText(String.valueOf(ins.getStock()));
        txtIMinimo.setText(String.valueOf(ins.getStockMinimo()));
        txtICosto.setText(String.valueOf(ins.getCostoUnitario()));
    }

    private void limpiarInsumo() {
        insumoSeleccionado = null;
        txtICodigo.setEditable(true);
        txtICodigo.setText("");
        txtINombre.setText("");
        txtIUnidad.setText("");
        txtIStock.setText("");
        txtIMinimo.setText("");
        txtICosto.setText("");
        tablaInsumos.clearSelection();
    }

    private void cargarInsumos() {
        modeloInsumos.setRowCount(0);
        Insumo[] lista = sistema.getInventario().listarInsumos();
        for (int i = 0; i < lista.length; i++) {
            Insumo s = lista[i];
            modeloInsumos.addRow(new Object[]{s.getCodigo(), s.getNombre(), s.getUnidad(), s.getStock(),
                s.getStockMinimo(), fmt(s.getCostoUnitario()), s.bajoStockMinimo() ? "BAJO MÍNIMO" : "OK"});
        }
    }
}
