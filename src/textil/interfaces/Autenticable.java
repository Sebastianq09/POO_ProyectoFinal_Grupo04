package textil.interfaces;

/**
 * Objetos que pueden iniciar sesión con usuario y contraseña.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public interface Autenticable {
    boolean autenticar(String usuario, String contrasena);
}
