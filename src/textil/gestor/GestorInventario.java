package textil.gestor;

import java.util.Arrays;
import textil.modelo.Insumo;
import textil.modelo.Tela;

/**
 * RF04 - Gestión de Materia Prima: telas e insumos (avíos), cada uno en su arreglo.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class GestorInventario {

    private Tela[] telas = new Tela[10];
    private int cantidadTelas = 0;
    private Insumo[] insumos = new Insumo[10];
    private int cantidadInsumos = 0;

    // ================================================================ TELAS

    public String registrarTela(Tela t) {
        String error = t.validar();
        if (error != null) {
            return error;
        }
        if (indiceTela(t.getCodigo()) >= 0) {
            return "Ya existe una tela con el código " + t.getCodigo() + ".";
        }
        if (buscarTela(t.getTipo(), t.getColor()) != null) {
            return "Ya existe la tela " + t.getDescripcion() + ". Modifique su stock.";
        }
        if (cantidadTelas == telas.length) {
            telas = Arrays.copyOf(telas, telas.length * 2);
        }
        telas[cantidadTelas++] = t;
        return null;
    }

    /** Modifica los datos de la tela manteniendo el mismo objeto (el código no cambia). */
    public String modificarTela(String codigo, Tela datos) {
        Tela t = buscarTela(codigo);
        if (t == null) {
            return "No se encontró la tela " + codigo + ".";
        }
        String error = datos.validar();
        if (error != null) {
            return error;
        }
        Tela otra = buscarTela(datos.getTipo(), datos.getColor());
        if (otra != null && otra != t) {
            return "Ya existe otra tela " + datos.getDescripcion() + ".";
        }
        t.actualizarDatos(datos);
        return null;
    }

    public String eliminarTela(String codigo) {
        int i = indiceTela(codigo);
        if (i < 0) {
            return "No se encontró la tela " + codigo + ".";
        }
        if (Sistema.getInstancia().getModelos().usaTela(telas[i])) {
            return "No se puede eliminar: la tela es la tela principal de un modelo.";
        }
        if (Sistema.getInstancia().getPedidos().telaReservada(telas[i]) > 0) {
            return "No se puede eliminar: la tela está reservada para pedidos pendientes de corte.";
        }
        for (int j = i; j < cantidadTelas - 1; j++) {
            telas[j] = telas[j + 1];
        }
        telas[--cantidadTelas] = null;
        return null;
    }

    public Tela buscarTela(String codigo) {
        int i = indiceTela(codigo);
        return i >= 0 ? telas[i] : null;
    }

    public Tela buscarTela(String tipo, String color) {
        for (int i = 0; i < cantidadTelas; i++) {
            if (telas[i].esMismaTela(tipo, color)) {
                return telas[i];
            }
        }
        return null;
    }

    public Tela[] listarTelas() {
        return Arrays.copyOf(telas, cantidadTelas);
    }

    /** Tipos de tela distintos (para filtros de la GUI). */
    public String[] listarTiposTela() {
        String[] tipos = new String[cantidadTelas];
        int n = 0;
        for (int i = 0; i < cantidadTelas; i++) {
            boolean existe = false;
            for (int j = 0; j < n; j++) {
                if (tipos[j].equalsIgnoreCase(telas[i].getTipo())) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                tipos[n++] = telas[i].getTipo();
            }
        }
        return Arrays.copyOf(tipos, n);
    }

    /** Colores disponibles para un tipo de tela (null = todos). */
    public String[] listarColores(String tipo) {
        String[] colores = new String[cantidadTelas];
        int n = 0;
        for (int i = 0; i < cantidadTelas; i++) {
            if (tipo != null && !telas[i].getTipo().equalsIgnoreCase(tipo)) {
                continue;
            }
            boolean existe = false;
            for (int j = 0; j < n; j++) {
                if (colores[j].equalsIgnoreCase(telas[i].getColor())) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                colores[n++] = telas[i].getColor();
            }
        }
        return Arrays.copyOf(colores, n);
    }

    public Tela[] telasBajoMinimo() {
        Tela[] r = new Tela[cantidadTelas];
        int n = 0;
        for (int i = 0; i < cantidadTelas; i++) {
            if (telas[i].bajoStockMinimo()) {
                r[n++] = telas[i];
            }
        }
        return Arrays.copyOf(r, n);
    }

    private int indiceTela(String codigo) {
        for (int i = 0; i < cantidadTelas; i++) {
            if (telas[i].getCodigo().equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }

    // ================================================================ INSUMOS

    public String registrarInsumo(Insumo ins) {
        String error = ins.validar();
        if (error != null) {
            return error;
        }
        if (indiceInsumo(ins.getCodigo()) >= 0) {
            return "Ya existe un insumo con el código " + ins.getCodigo() + ".";
        }
        if (cantidadInsumos == insumos.length) {
            insumos = Arrays.copyOf(insumos, insumos.length * 2);
        }
        insumos[cantidadInsumos++] = ins;
        return null;
    }

    public String modificarInsumo(String codigo, Insumo datos) {
        Insumo ins = buscarInsumo(codigo);
        if (ins == null) {
            return "No se encontró el insumo " + codigo + ".";
        }
        String error = datos.validar();
        if (error != null) {
            return error;
        }
        ins.actualizarDatos(datos);
        return null;
    }

    public String eliminarInsumo(String codigo) {
        int i = indiceInsumo(codigo);
        if (i < 0) {
            return "No se encontró el insumo " + codigo + ".";
        }
        if (Sistema.getInstancia().getModelos().usaInsumo(insumos[i])) {
            return "No se puede eliminar: el insumo es requerido por un modelo de prenda.";
        }
        for (int j = i; j < cantidadInsumos - 1; j++) {
            insumos[j] = insumos[j + 1];
        }
        insumos[--cantidadInsumos] = null;
        return null;
    }

    public Insumo buscarInsumo(String codigo) {
        int i = indiceInsumo(codigo);
        return i >= 0 ? insumos[i] : null;
    }

    public Insumo[] listarInsumos() {
        return Arrays.copyOf(insumos, cantidadInsumos);
    }

    public Insumo[] insumosBajoMinimo() {
        Insumo[] r = new Insumo[cantidadInsumos];
        int n = 0;
        for (int i = 0; i < cantidadInsumos; i++) {
            if (insumos[i].bajoStockMinimo()) {
                r[n++] = insumos[i];
            }
        }
        return Arrays.copyOf(r, n);
    }

    private int indiceInsumo(String codigo) {
        for (int i = 0; i < cantidadInsumos; i++) {
            if (insumos[i].getCodigo().equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
