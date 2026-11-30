package textil.modelo;

import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Servicio de acabado: estampado, bordado de logo, empaque personalizado (RF04).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class ServicioAcabado implements Validable {

    private String codigo;
    private String nombre;
    private double precioPorPrenda;
    private double costoPorPrenda;
    private boolean requiereEtapaAcabado;  // estampado o bordado -> pasa por "En Acabado"
    private boolean esLogo;                // aplica logo (precio especial institucional)

    public ServicioAcabado(String codigo, String nombre, double precioPorPrenda, double costoPorPrenda,
            boolean requiereEtapaAcabado, boolean esLogo) {
        this.codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        this.nombre = nombre == null ? "" : nombre.trim();
        this.precioPorPrenda = precioPorPrenda;
        this.costoPorPrenda = costoPorPrenda;
        this.requiereEtapaAcabado = requiereEtapaAcabado;
        this.esLogo = esLogo;
    }

    @Override
    public String validar() {
        if (Validador.vacio(codigo)) {
            return "El código del servicio es obligatorio.";
        }
        if (Validador.vacio(nombre)) {
            return "El nombre del servicio es obligatorio.";
        }
        if (precioPorPrenda <= 0) {
            return "El precio por prenda debe ser mayor a cero.";
        }
        if (costoPorPrenda < 0) {
            return "El costo por prenda no puede ser negativo.";
        }
        return null;
    }

    /** Actualiza los datos manteniendo el mismo objeto (los paquetes lo referencian). */
    public void actualizarDatos(ServicioAcabado otro) {
        this.nombre = otro.nombre;
        this.precioPorPrenda = otro.precioPorPrenda;
        this.costoPorPrenda = otro.costoPorPrenda;
        this.requiereEtapaAcabado = otro.requiereEtapaAcabado;
        this.esLogo = otro.esLogo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioPorPrenda() {
        return precioPorPrenda;
    }

    public double getCostoPorPrenda() {
        return costoPorPrenda;
    }

    public boolean isRequiereEtapaAcabado() {
        return requiereEtapaAcabado;
    }

    public boolean isEsLogo() {
        return esLogo;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + String.format(" (S/ %.2f c/u)", precioPorPrenda);
    }
}
