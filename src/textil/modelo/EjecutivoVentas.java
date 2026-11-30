package textil.modelo;

/**
 * Ejecutivo de Ventas: gestiona clientes, pedidos y cobros.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class EjecutivoVentas extends Empleado {

    public static final String ROL = "Ejecutivo de Ventas";

    public EjecutivoVentas(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String[] getOpciones() {
        return new String[]{
            Opcion.CLIENTES, Opcion.NUEVO_PEDIDO, Opcion.PEDIDOS, Opcion.COMPROBANTES,
            Opcion.STOCK_TELAS, Opcion.TABLERO
        };
    }
}
