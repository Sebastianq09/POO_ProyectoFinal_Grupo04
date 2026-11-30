package textil.modelo;

/**
 * Cliente institucional (colegios y empresas): precio especial en uniformes
 * con logo. Si el pedido incluye un servicio de logo (estampado o bordado),
 * obtiene 15% de descuento sobre las prendas.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class ClienteInstitucional extends Cliente {

    public static final String TIPO = "Institucional";
    public static final double PORCENTAJE = 0.15;

    public ClienteInstitucional(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularDescuento(Pedido pedido) {
        if (pedido.tieneServicioLogo()) {
            return pedido.calcularSubtotalPrendas() * PORCENTAJE;
        }
        return 0;
    }

    @Override
    public String descripcionDescuento() {
        return "15% en uniformes con logo";
    }
}
