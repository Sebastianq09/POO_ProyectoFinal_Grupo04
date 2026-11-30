package textil.modelo;

/**
 * Cliente minorista: no tiene descuento.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class ClienteMinorista extends Cliente {

    public static final String TIPO = "Minorista";

    public ClienteMinorista(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre, telefono, correo, direccion);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularDescuento(Pedido pedido) {
        return 0;
    }

    @Override
    public String descripcionDescuento() {
        return "Sin descuento";
    }
}
