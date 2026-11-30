package textil.modelo;

import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Clase base abstracta para empleados y clientes.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public abstract class Persona implements Validable {

    protected String documento;
    protected String nombre;

    public Persona(String documento, String nombre) {
        this.documento = documento == null ? "" : documento.trim();
        this.nombre = nombre == null ? "" : nombre.trim();
    }

    /** Cada subclase define su nombre para mostrar. */
    public abstract String getNombreCompleto();

    @Override
    public String validar() {
        if (Validador.vacio(documento)) {
            return "El documento es obligatorio.";
        }
        if (Validador.vacio(nombre)) {
            return "El nombre es obligatorio.";
        }
        return null;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
