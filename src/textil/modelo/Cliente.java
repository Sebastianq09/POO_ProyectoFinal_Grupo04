package textil.modelo;

import textil.interfaces.Descontable;
import textil.util.Validador;

/**
 * Cliente de la empresa. Es abstracta: cada tipo de cliente calcula su
 * descuento de forma distinta (polimorfismo, RF03).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public abstract class Cliente extends Persona implements Descontable {

    protected String telefono;
    protected String correo;
    protected String direccion;

    public Cliente(String documento, String nombre, String telefono, String correo, String direccion) {
        super(documento, nombre);
        this.telefono = telefono == null ? "" : telefono.trim();
        this.correo = correo == null ? "" : correo.trim();
        this.direccion = direccion == null ? "" : direccion.trim();
    }

    /** Minorista, Mayorista o Institucional. */
    public abstract String getTipo();

    public boolean tieneRuc() {
        return Validador.esRuc(documento);
    }

    @Override
    public String validar() {
        if (!Validador.esDni(documento) && !Validador.esRuc(documento)) {
            return "El documento debe ser un DNI (8 dígitos) o un RUC válido (11 dígitos, inicia en 10 o 20).";
        }
        if (Validador.vacio(nombre)) {
            return "Los nombres o la razón social son obligatorios.";
        }
        if (!Validador.soloDigitos(telefono, 9)) {
            return "El teléfono debe tener 9 dígitos.";
        }
        if (!Validador.esCorreo(correo)) {
            return "El correo electrónico no es válido.";
        }
        if (Validador.vacio(direccion)) {
            return "La dirección es obligatoria.";
        }
        return null;
    }

    @Override
    public String getNombreCompleto() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    @Override
    public String toString() {
        return nombre + " (" + documento + ")";
    }
}
