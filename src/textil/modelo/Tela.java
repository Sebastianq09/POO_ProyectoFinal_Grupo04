package textil.modelo;

import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Tela del almacén (RF04).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class Tela implements Validable {

    private String codigo;
    private String tipo;
    private String color;
    private double metrosStock;
    private double costoMetro;
    private double stockMinimo;

    public Tela(String codigo, String tipo, String color, double metrosStock, double costoMetro, double stockMinimo) {
        this.codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        this.tipo = tipo == null ? "" : tipo.trim();
        this.color = color == null ? "" : color.trim().toLowerCase();
        this.metrosStock = metrosStock;
        this.costoMetro = costoMetro;
        this.stockMinimo = stockMinimo;
    }

    @Override
    public String validar() {
        if (Validador.vacio(codigo)) {
            return "El código de la tela es obligatorio.";
        }
        if (Validador.vacio(tipo)) {
            return "El tipo de tela es obligatorio.";
        }
        if (Validador.vacio(color)) {
            return "El color es obligatorio.";
        }
        if (metrosStock < 0) {
            return "Los metros en stock no pueden ser negativos.";
        }
        if (costoMetro <= 0) {
            return "El costo por metro debe ser mayor a cero.";
        }
        if (stockMinimo < 0) {
            return "El stock mínimo no puede ser negativo.";
        }
        return null;
    }

    /** Actualiza los datos manteniendo el mismo objeto (los modelos lo referencian). */
    public void actualizarDatos(Tela otra) {
        this.tipo = otra.tipo;
        this.color = otra.color;
        this.metrosStock = otra.metrosStock;
        this.costoMetro = otra.costoMetro;
        this.stockMinimo = otra.stockMinimo;
    }

    public boolean esMismaTela(String tipo, String color) {
        return this.tipo.equalsIgnoreCase(tipo) && this.color.equalsIgnoreCase(color);
    }

    public boolean bajoStockMinimo() {
        return metrosStock < stockMinimo;
    }

    public void descontar(double metros) {
        metrosStock -= metros;
    }

    public void agregar(double metros) {
        metrosStock += metros;
    }

    public String getDescripcion() {
        return tipo + " color " + color;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public String getColor() {
        return color;
    }

    public double getMetrosStock() {
        return metrosStock;
    }

    public double getCostoMetro() {
        return costoMetro;
    }

    public double getStockMinimo() {
        return stockMinimo;
    }

    @Override
    public String toString() {
        return codigo + " - " + getDescripcion();
    }
}
