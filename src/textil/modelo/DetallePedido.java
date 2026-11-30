package textil.modelo;

/**
 * Línea del pedido: modelo, color, talla y cantidad.
 * El precio se copia al registrar para que no cambie si luego se modifica el modelo.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class DetallePedido {

    private ModeloPrenda modelo;
    private String color;
    private Talla talla;
    private int cantidad;
    private double precioUnitario;
    private double costoUnitario;

    public DetallePedido(ModeloPrenda modelo, String color, Talla talla, int cantidad) {
        this.modelo = modelo;
        this.color = color;
        this.talla = talla;
        this.cantidad = cantidad;
        this.precioUnitario = modelo.getPrecioVenta();
        this.costoUnitario = modelo.calcularCostoProduccion(talla); // polimorfismo
    }

    public double getSubtotal() {
        return precioUnitario * cantidad;
    }

    public double getCostoTotal() {
        return costoUnitario * cantidad;
    }

    public ModeloPrenda getModelo() {
        return modelo;
    }

    public String getColor() {
        return color;
    }

    public Talla getTalla() {
        return talla;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public String getDescripcion() {
        return modelo.getNombre() + " - " + color + " - Talla " + talla;
    }
}
