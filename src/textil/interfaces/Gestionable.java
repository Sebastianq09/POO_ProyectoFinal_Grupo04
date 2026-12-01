package textil.interfaces;

/**
 * Operaciones CRUD que implementan todos los gestores.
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
