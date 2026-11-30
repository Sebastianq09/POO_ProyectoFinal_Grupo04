package textil.gestor;

import java.util.Arrays;
import textil.interfaces.Gestionable;
import textil.modelo.Administrador;
import textil.modelo.Empleado;

/**
 * RF01 - Gestión de Personal. Los empleados se almacenan en un arreglo de objetos.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class GestorEmpleados implements Gestionable<Empleado> {

    private Empleado[] empleados = new Empleado[10];
    private int cantidad = 0;

    @Override
    public String registrar(Empleado e) {
        String error = e.validar();
        if (error != null) {
            return error;
        }
        if (indicePorDni(e.getDocumento()) >= 0) {
            return "Ya existe un empleado con el DNI " + e.getDocumento() + ".";
        }
        if (indicePorUsuario(e.getUsuario()) >= 0) {
            return "El usuario '" + e.getUsuario() + "' ya está en uso.";
        }
        if (cantidad == empleados.length) {
            empleados = Arrays.copyOf(empleados, empleados.length * 2);
        }
        empleados[cantidad++] = e;
        return null;
    }

    /** Reemplaza el empleado con el DNI indicado (permite cambiar de rol). */
    @Override
    public String modificar(String dniOriginal, Empleado nuevo) {
        int indice = indicePorDni(dniOriginal);
        if (indice < 0) {
            return "No se encontró el empleado con DNI " + dniOriginal + ".";
        }
        String error = nuevo.validar();
        if (error != null) {
            return error;
        }
        int otroDni = indicePorDni(nuevo.getDocumento());
        if (otroDni >= 0 && otroDni != indice) {
            return "Ya existe otro empleado con el DNI " + nuevo.getDocumento() + ".";
        }
        int otroUsuario = indicePorUsuario(nuevo.getUsuario());
        if (otroUsuario >= 0 && otroUsuario != indice) {
            return "El usuario '" + nuevo.getUsuario() + "' ya está en uso.";
        }
        if (empleados[indice] instanceof Administrador && !(nuevo instanceof Administrador)
                && contarAdministradores() == 1) {
            return "No puede cambiar el rol del único Administrador del sistema.";
        }
        Sistema sistema = Sistema.getInstancia();
        if (sistema.getUsuarioActual() == empleados[indice] && !nuevo.getRol().equals(empleados[indice].getRol())) {
            return "No puede cambiar su propio rol mientras tiene la sesión iniciada.";
        }
        sistema.getPedidos().reemplazarEmpleado(empleados[indice], nuevo);
        if (sistema.getUsuarioActual() == empleados[indice]) {
            sistema.setUsuarioActual(nuevo);
        }
        empleados[indice] = nuevo;
        return null;
    }

    @Override
    public String eliminar(String dni) {
        int indice = indicePorDni(dni);
        if (indice < 0) {
            return "No se encontró el empleado con DNI " + dni + ".";
        }
        Empleado actual = Sistema.getInstancia().getUsuarioActual();
        if (actual != null && actual.getDocumento().equals(dni)) {
            return "No puede eliminar su propia cuenta mientras tiene la sesión iniciada.";
        }
        if (empleados[indice] instanceof Administrador && contarAdministradores() == 1) {
            return "No puede eliminar al único Administrador del sistema.";
        }
        for (int i = indice; i < cantidad - 1; i++) {
            empleados[i] = empleados[i + 1];
        }
        empleados[--cantidad] = null;
        return null;
    }

    @Override
    public Empleado buscar(String dni) {
        int i = indicePorDni(dni);
        return i >= 0 ? empleados[i] : null;
    }

    /** RF09: devuelve el empleado si las credenciales son correctas, o null. */
    public Empleado autenticar(String usuario, String contrasena) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].autenticar(usuario, contrasena)) {
                return empleados[i];
            }
        }
        return null;
    }

    @Override
    public Empleado[] listar() {
        return Arrays.copyOf(empleados, cantidad);
    }

    @Override
    public int getCantidad() {
        return cantidad;
    }

    private int indicePorDni(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].getDocumento().equals(dni)) {
                return i;
            }
        }
        return -1;
    }

    private int indicePorUsuario(String usuario) {
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i].getUsuario().equalsIgnoreCase(usuario)) {
                return i;
            }
        }
        return -1;
    }

    private int contarAdministradores() {
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            if (empleados[i] instanceof Administrador) {
                n++;
            }
        }
        return n;
    }
}
