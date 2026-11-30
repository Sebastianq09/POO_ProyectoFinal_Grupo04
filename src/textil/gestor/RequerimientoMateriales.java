package textil.gestor;

import java.util.Arrays;
import textil.modelo.Insumo;
import textil.modelo.ModeloPrenda;
import textil.modelo.Talla;
import textil.modelo.Tela;

/**
 * Acumula la tela (con 5% de merma) y los insumos que requiere un pedido.
 * Usa arreglos paralelos: telas[i] requiere metros[i].
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class RequerimientoMateriales {

    private Tela[] telas = new Tela[10];
    private double[] metros = new double[10];     // incluye merma
    private double[] mermas = new double[10];
    private int cantidadTelas = 0;

    private Insumo[] insumos = new Insumo[10];
    private int[] cantidades = new int[10];
    private int cantidadInsumos = 0;

    private String error; // ej.: no existe la tela en el color solicitado

    /** Agrega lo que necesitan 'cantidad' prendas de un modelo en una talla y color. */
    public void agregar(ModeloPrenda modelo, Talla talla, String color, int cantidad,
            GestorInventario inventario, double porcentajeMerma) {
        Tela tela = inventario.buscarTela(modelo.getTelaPrincipal().getTipo(), color);
        if (tela == null) {
            error = "No existe la tela " + modelo.getTelaPrincipal().getTipo() + " en color " + color
                    + " (requerida por " + modelo.getNombre() + ").";
            return;
        }
        double neto = modelo.getConsumo(talla) * cantidad;
        agregarTela(tela, neto * (1 + porcentajeMerma), neto * porcentajeMerma);
        for (int i = 0; i < modelo.getCantidadInsumos(); i++) {
            agregarInsumo(modelo.getInsumo(i), modelo.getCantidadInsumo(i) * cantidad);
        }
    }

    private void agregarTela(Tela tela, double m, double merma) {
        for (int i = 0; i < cantidadTelas; i++) {
            if (telas[i] == tela) {
                metros[i] += m;
                mermas[i] += merma;
                return;
            }
        }
        if (cantidadTelas == telas.length) {
            telas = Arrays.copyOf(telas, telas.length * 2);
            metros = Arrays.copyOf(metros, metros.length * 2);
            mermas = Arrays.copyOf(mermas, mermas.length * 2);
        }
        telas[cantidadTelas] = tela;
        metros[cantidadTelas] = m;
        mermas[cantidadTelas] = merma;
        cantidadTelas++;
    }

    private void agregarInsumo(Insumo insumo, int c) {
        for (int i = 0; i < cantidadInsumos; i++) {
            if (insumos[i] == insumo) {
                cantidades[i] += c;
                return;
            }
        }
        if (cantidadInsumos == insumos.length) {
            insumos = Arrays.copyOf(insumos, insumos.length * 2);
            cantidades = Arrays.copyOf(cantidades, cantidades.length * 2);
        }
        insumos[cantidadInsumos] = insumo;
        cantidades[cantidadInsumos] = c;
        cantidadInsumos++;
    }

    public double getMetros(Tela t) {
        for (int i = 0; i < cantidadTelas; i++) {
            if (telas[i] == t) {
                return metros[i];
            }
        }
        return 0;
    }

    public int getCantidad(Insumo ins) {
        for (int i = 0; i < cantidadInsumos; i++) {
            if (insumos[i] == ins) {
                return cantidades[i];
            }
        }
        return 0;
    }

    public double getMetrosTotales() {
        double t = 0;
        for (int i = 0; i < cantidadTelas; i++) {
            t += metros[i];
        }
        return t;
    }

    public double getMermaTotal() {
        double t = 0;
        for (int i = 0; i < cantidadTelas; i++) {
            t += mermas[i];
        }
        return t;
    }

    public Tela getTela(int i) {
        return telas[i];
    }

    public double getMetros(int i) {
        return metros[i];
    }

    public int getCantidadTelas() {
        return cantidadTelas;
    }

    public Insumo getInsumo(int i) {
        return insumos[i];
    }

    public int getCantidadInsumo(int i) {
        return cantidades[i];
    }

    public int getCantidadInsumos() {
        return cantidadInsumos;
    }

    public String getError() {
        return error;
    }
}
