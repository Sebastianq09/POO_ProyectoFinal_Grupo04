package textil.modelo;

/**
 * Administrador: gestiona personal, modelos, precios, telas, insumos,
 * servicios, paquetes y consulta reportes gerenciales.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Administrador extends Empleado {

    public static final String ROL = "Administrador";

    public Administrador(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String[] getOpciones() {
        return new String[]{
            Opcion.EMPLEADOS, Opcion.MODELOS, Opcion.MATERIA_PRIMA, Opcion.SERVICIOS_PAQUETES,
            Opcion.REPORTES, Opcion.TABLERO, Opcion.STOCK_TELAS
        };
    }
}
