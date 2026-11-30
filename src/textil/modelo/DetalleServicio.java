package textil.modelo;

/**
 * Servicio de acabado solicitado en un pedido. Se aplica a las prendas sueltas
 * del pedido (los paquetes ya traen sus servicios incluidos).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class DetalleServicio {

    private ServicioAcabado servicio;
    private double precioPorPrenda;
    private double costoPorPrenda;

    public DetalleServicio(ServicioAcabado servicio) {
        this.servicio = servicio;
        this.precioPorPrenda = servicio.getPrecioPorPrenda();
        this.costoPorPrenda = servicio.getCostoPorPrenda();
    }

    public double getSubtotal(int prendas) {
        return precioPorPrenda * prendas;
    }

    public double getCosto(int prendas) {
        return costoPorPrenda * prendas;
    }

    public ServicioAcabado getServicio() {
        return servicio;
    }

    public double getPrecioPorPrenda() {
        return precioPorPrenda;
    }
}
