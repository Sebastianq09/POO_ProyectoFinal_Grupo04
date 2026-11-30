package textil.interfaces;

/**
 * Operaciones CRUD que implementan todos los gestores.
 * Los métodos que modifican datos devuelven null si la operación fue exitosa
 * o un mensaje con la causa del error.
 *
 * @param <T> tipo de objeto que se gestiona
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public interface Gestionable<T> {
    String registrar(T objeto);

    String modificar(String clave, T nuevo);

    String eliminar(String clave);

    T buscar(String clave);

    T[] listar();

    int getCantidad();
}
