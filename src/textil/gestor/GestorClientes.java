package textil.gestor;

import java.util.Arrays;
import textil.interfaces.Gestionable;
import textil.modelo.Cliente;

/**
 * RF03 - Gestión de Clientes. Arreglo de objetos con documento único.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class GestorClientes implements Gestionable<Cliente> {

    private Cliente[] clientes = new Cliente[10];
    private int cantidad = 0;

    @Override
    public String registrar(Cliente c) {
        String error = c.validar();
        if (error != null) {
            return error;
        }
        if (indice(c.getDocumento()) >= 0) {
            return "Ya existe un cliente con el documento " + c.getDocumento() + ".";
        }
        if (cantidad == clientes.length) {
            clientes = Arrays.copyOf(clientes, clientes.length * 2);
        }
        clientes[cantidad++] = c;
        return null;
    }

    @Override
    public String modificar(String documento, Cliente nuevo) {
        int i = indice(documento);
        if (i < 0) {
            return "No se encontró el cliente con documento " + documento + ".";
        }
        String error = nuevo.validar();
        if (error != null) {
            return error;
        }
        int otro = indice(nuevo.getDocumento());
        if (otro >= 0 && otro != i) {
            return "Ya existe otro cliente con el documento " + nuevo.getDocumento() + ".";
        }
        // los pedidos pasan a referenciar el cliente actualizado (puede haber cambiado de tipo)
        Sistema.getInstancia().getPedidos().reemplazarCliente(clientes[i], nuevo);
        clientes[i] = nuevo;
        return null;
    }

    @Override
    public String eliminar(String documento) {
        int i = indice(documento);
        if (i < 0) {
            return "No se encontró el cliente con documento " + documento + ".";
        }
        if (Sistema.getInstancia().getPedidos().clienteTienePedidos(clientes[i])) {
            return "No se puede eliminar: el cliente tiene pedidos registrados.";
        }
        for (int j = i; j < cantidad - 1; j++) {
            clientes[j] = clientes[j + 1];
        }
        clientes[--cantidad] = null;
        return null;
    }

    @Override
    public Cliente buscar(String documento) {
        int i = indice(documento);
        return i >= 0 ? clientes[i] : null;
    }

    @Override
    public Cliente[] listar() {
        return Arrays.copyOf(clientes, cantidad);
    }

    @Override
    public int getCantidad() {
        return cantidad;
    }

    private int indice(String documento) {
        for (int i = 0; i < cantidad; i++) {
            if (clientes[i].getDocumento().equals(documento)) {
                return i;
            }
        }
        return -1;
    }
}
