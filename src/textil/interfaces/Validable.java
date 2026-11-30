package textil.interfaces;

/**
 * Todo objeto que puede validar sus propios datos.
 * Devuelve null si los datos son correctos o un mensaje con la causa del error.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public interface Validable {
    String validar();
}
