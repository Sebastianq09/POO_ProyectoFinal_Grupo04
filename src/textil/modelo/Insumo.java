package textil.modelo;

import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Insumo o avío: botones, cierres, etiquetas, hilos, etc. (RF04).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class Insumo implements Validable {

    private String codigo;
    private String nombre;
    private String unidad;
    private int stock;
    private int stockMinimo;
    private double costoUnitario;

    public Insumo(String codigo, String nombre, String unidad, int stock, int stockMinimo, double costoUnitario) {
        this.codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        this.nombre = nombre == null ? "" : nombre.trim();
        this.unidad = unidad == null ? "" : unidad.trim();
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.costoUnitario = costoUnitario;
    }

    @Override
    public String validar() {
        if (Validador.vacio(codigo)) {
            return "El código del insumo es obligatorio.";
        }
        if (Validador.vacio(nombre)) {
            return "El nombre del insumo es obligatorio.";
        }
        if (Validador.vacio(unidad)) {
            return "La unidad de medida es obligatoria.";
        }
        if (stock < 0 || stockMinimo < 0) {
            return "El stock y el stock mínimo no pueden ser negativos.";
        }
        if (costoUnitario < 0) {
            return "El costo unitario no puede ser negativo.";
        }
        return null;
    }

    /** Actualiza los datos manteniendo el mismo objeto (los modelos lo referencian). */
    public void actualizarDatos(Insumo otro) {
        this.nombre = otro.nombre;
        this.unidad = otro.unidad;
        this.stock = otro.stock;
        this.stockMinimo = otro.stockMinimo;
        this.costoUnitario = otro.costoUnitario;
    }

    public boolean bajoStockMinimo() {
        return stock < stockMinimo;
    }

    public void descontar(int cantidad) {
        stock -= cantidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUnidad() {
        return unidad;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
