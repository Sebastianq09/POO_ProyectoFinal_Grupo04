package textil.gestor;

import textil.modelo.Empleado;

/**
 * Punto de acceso único a todos los gestores (patrón Singleton).
 * Mantiene en memoria los arreglos de objetos mientras la aplicación está abierta.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Sistema {

    private static Sistema instancia;

    private final GestorEmpleados empleados = new GestorEmpleados();
    private final GestorModelos modelos = new GestorModelos();
    private final GestorClientes clientes = new GestorClientes();
    private final GestorInventario inventario = new GestorInventario();
    private final GestorServicios servicios = new GestorServicios();
    private final GestorPedidos pedidos = new GestorPedidos();
    private final GestorComprobantes comprobantes = new GestorComprobantes();
    private final GestorReportes reportes = new GestorReportes();

    private Empleado usuarioActual;

    private Sistema() {
    }

    public static Sistema getInstancia() {
        if (instancia == null) {
            instancia = new Sistema();
        }
        return instancia;
    }

    /** RF09: inicia sesión. Devuelve el empleado autenticado o null. */
    public Empleado iniciarSesion(String usuario, String contrasena) {
        usuarioActual = empleados.autenticar(usuario, contrasena);
        return usuarioActual;
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public Empleado getUsuarioActual() {
        return usuarioActual;
    }

    void setUsuarioActual(Empleado e) {
        usuarioActual = e;
    }

    public GestorEmpleados getEmpleados() {
        return empleados;
    }

    public GestorModelos getModelos() {
        return modelos;
    }

    public GestorClientes getClientes() {
        return clientes;
    }

    public GestorInventario getInventario() {
        return inventario;
    }

    public GestorServicios getServicios() {
        return servicios;
    }

    public GestorPedidos getPedidos() {
        return pedidos;
    }

    public GestorComprobantes getComprobantes() {
        return comprobantes;
    }

    public GestorReportes getReportes() {
        return reportes;
    }
}
