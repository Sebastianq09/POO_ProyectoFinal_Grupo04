package textil.modelo;

/**
 * Jefe de Producción: registra el avance de producción y el control de calidad.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class JefeProduccion extends Empleado {

    public static final String ROL = "Jefe de Producción";

    public JefeProduccion(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String[] getOpciones() {
        return new String[]{
            Opcion.PRODUCCION, Opcion.TABLERO, Opcion.STOCK_TELAS
        };
    }
}
