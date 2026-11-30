package textil.modelo;

/**
 * Paquete promocional solicitado en un pedido: todas sus prendas se fabrican
 * en la talla y el color indicados.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class DetallePaquete {

    private PaquetePromocional paquete;
    private Talla talla;
    private String color;
    private int cantidad;
    private double precioPaquete;
    private double costoPaquete;

    public DetallePaquete(PaquetePromocional paquete, Talla talla, String color, int cantidad) {
        this.paquete = paquete;
        this.talla = talla;
        this.color = color;
        this.cantidad = cantidad;
        this.precioPaquete = paquete.getPrecioPromocional();
        this.costoPaquete = paquete.calcularCostoProduccion(talla);
    }

    public int getTotalPrendas() {
        return paquete.getPrendasPorPaquete() * cantidad;
    }

    public double getSubtotal() {
        return precioPaquete * cantidad;
    }

    public double getCostoTotal() {
        return costoPaquete * cantidad;
    }

    public PaquetePromocional getPaquete() {
        return paquete;
    }

    public Talla getTalla() {
        return talla;
    }

    public String getColor() {
        return color;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioPaquete() {
        return precioPaquete;
    }

    public String getDescripcion() {
        return paquete.getNombre() + " - " + color + " - Talla " + talla;
    }
}
