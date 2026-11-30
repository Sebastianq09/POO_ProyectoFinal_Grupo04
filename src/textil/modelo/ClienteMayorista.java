package textil.modelo;

/**
 * Cliente mayorista: descuento por volumen a partir de 200 prendas por pedido.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class ClienteMayorista extends Cliente {

    public static final String TIPO = "Mayorista";
    public static final int PRENDAS_MINIMAS = 200;
    public static final double PORCENTAJE = 0.10;

    public ClienteMayorista(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularDescuento(Pedido pedido) {
        if (pedido.getTotalPrendasSueltas() + pedido.getTotalPrendasPaquetes() >= PRENDAS_MINIMAS) {
            return pedido.calcularSubtotalPrendas() * PORCENTAJE;
        }
        return 0;
    }

    @Override
    public String descripcionDescuento() {
        return "10% por volumen (desde " + PRENDAS_MINIMAS + " prendas)";
    }
}
