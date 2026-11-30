package textil.modelo;

import textil.interfaces.Costeable;
import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Modelo de prenda (RF02). Clase abstracta: el costo de producción se resuelve
 * por polimorfismo en cada subclase (Polo, Jean, Casaca).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public abstract class ModeloPrenda implements Costeable, Validable {

    public static final int MAX_INSUMOS = 3;

    protected String codigo;
    protected String nombre;
    protected Tela telaPrincipal;          // tela de referencia (tipo y costo por metro)
    protected double[] consumoPorTalla;    // metros por prenda, índice = Talla.ordinal()
    protected int minutosConfeccion;
    protected double precioVenta;
    protected double costoCostura;
    protected boolean activo;
    protected Insumo[] insumos;            // insumos requeridos por prenda
    protected int[] cantidadesInsumo;      // cantidad de cada insumo por prenda
    protected int cantidadInsumos;

    public ModeloPrenda(String codigo, String nombre, Tela telaPrincipal, double[] consumoPorTalla,
            int minutosConfeccion, double precioVenta, double costoCostura, boolean activo) {
        this.codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        this.nombre = nombre == null ? "" : nombre.trim();
        this.telaPrincipal = telaPrincipal;
        this.consumoPorTalla = consumoPorTalla;
        this.minutosConfeccion = minutosConfeccion;
        this.precioVenta = precioVenta;
        this.costoCostura = costoCostura;
        this.activo = activo;
        this.insumos = new Insumo[MAX_INSUMOS];
        this.cantidadesInsumo = new int[MAX_INSUMOS];
        this.cantidadInsumos = 0;
    }

    /** Polo, Jean o Casaca. */
    public abstract String getTipo();

    /** Explicación del cálculo del costo (se muestra en la GUI). */
    public abstract String getDetalleCosto(Talla talla);

    /** Método polimórfico: cada subclase lo sobrescribe. */
    @Override
    public abstract double calcularCostoProduccion(Talla talla);

    /** Costo de la tela de una prenda en la talla indicada. */
    protected double costoTela(Talla talla) {
        return getConsumo(talla) * telaPrincipal.getCostoMetro();
    }

    public boolean agregarInsumo(Insumo insumo, int cantidad) {
        if (insumo == null || cantidad <= 0 || cantidadInsumos >= MAX_INSUMOS) {
            return false;
        }
        insumos[cantidadInsumos] = insumo;
        cantidadesInsumo[cantidadInsumos] = cantidad;
        cantidadInsumos++;
        return true;
    }

    public boolean usaInsumo(Insumo insumo) {
        for (int i = 0; i < cantidadInsumos; i++) {
            if (insumos[i] == insumo) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String validar() {
        if (Validador.vacio(codigo)) {
            return "El código del modelo es obligatorio.";
        }
        if (Validador.vacio(nombre)) {
            return "El nombre del modelo es obligatorio.";
        }
        if (telaPrincipal == null) {
            return "Debe seleccionar la tela principal.";
        }
        if (consumoPorTalla == null || consumoPorTalla.length != Talla.values().length) {
            return "Debe indicar el consumo de tela para las tallas S, M, L y XL.";
        }
        for (int i = 0; i < consumoPorTalla.length; i++) {
            if (consumoPorTalla[i] <= 0) {
                return "El consumo de tela de la talla " + Talla.values()[i] + " debe ser mayor a cero.";
            }
        }
        if (minutosConfeccion <= 0) {
            return "El tiempo de confección debe ser mayor a cero.";
        }
        if (costoCostura < 0) {
            return "El costo de costura no puede ser negativo.";
        }
        if (precioVenta <= 0) {
            return "El precio de venta debe ser mayor a cero.";
        }
        if (precioVenta <= calcularCostoProduccion(Talla.XL)) {
            return "El precio de venta debe ser mayor al costo de producción (S/ "
                    + String.format("%.2f", calcularCostoProduccion(Talla.XL)) + " en talla XL).";
        }
        return null;
    }

    public double getConsumo(Talla talla) {
        return consumoPorTalla[talla.ordinal()];
    }

    public String getEstado() {
        return activo ? "Activo" : "Descontinuado";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Tela getTelaPrincipal() {
        return telaPrincipal;
    }

    public double[] getConsumoPorTalla() {
        return consumoPorTalla;
    }

    public int getMinutosConfeccion() {
        return minutosConfeccion;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public double getCostoCostura() {
        return costoCostura;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Insumo getInsumo(int i) {
        return insumos[i];
    }

    public int getCantidadInsumo(int i) {
        return cantidadesInsumo[i];
    }

    public int getCantidadInsumos() {
        return cantidadInsumos;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
