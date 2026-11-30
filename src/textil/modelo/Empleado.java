package textil.modelo;

import textil.interfaces.Autenticable;
import textil.util.Validador;

/**
 * Empleado de la empresa. Es abstracta: cada rol es una subclase que define
 * su nombre de rol y las opciones de menú a las que tiene acceso (polimorfismo).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public abstract class Empleado extends Persona implements Autenticable {

    protected String apellidos;
    protected String usuario;
    protected String contrasena;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres);
        this.apellidos = apellidos == null ? "" : apellidos.trim();
        this.usuario = usuario == null ? "" : usuario.trim();
        this.contrasena = contrasena == null ? "" : contrasena;
    }

    /** Nombre del rol (Administrador, Ejecutivo de Ventas, Jefe de Producción). */
    public abstract String getRol();

    /** Opciones de menú habilitadas para el rol. */
    public abstract String[] getOpciones();

    public boolean tieneAcceso(String opcion) {
        String[] opciones = getOpciones();
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(opcion)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean autenticar(String usuario, String contrasena) {
        return this.usuario.equals(usuario) && this.contrasena.equals(contrasena);
    }

    @Override
    public String validar() {
        if (!Validador.esDni(documento)) {
            return "El DNI debe tener exactamente 8 dígitos.";
        }
        if (Validador.vacio(nombre)) {
            return "Los nombres son obligatorios.";
        }
        if (Validador.vacio(apellidos)) {
            return "Los apellidos son obligatorios.";
        }
        if (Validador.vacio(usuario)) {
            return "El usuario es obligatorio.";
        }
        if (usuario.contains(" ")) {
            return "El usuario no puede contener espacios.";
        }
        if (contrasena == null || contrasena.length() < 4) {
            return "La contraseña debe tener al menos 4 caracteres.";
        }
        return null;
    }

    @Override
    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
