package textil.modelo;

import textil.util.Validador;

/**
 * Boleta de venta: para personas naturales (DNI) o cualquier cliente que no solicite factura.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class Boleta extends Comprobante {

    public static final String TIPO = "Boleta";

    public Boleta(Pedido pedido, String documento, String nombre) {
        super(pedido, documento, nombre);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getSerie() {
        return "B001";
    }

    @Override
    public String validar() {
        if (!Validador.esDni(documentoCliente) && !Validador.esRuc(documentoCliente)) {
            return "Ingrese un DNI (8 dígitos) o RUC válido para la boleta.";
        }
        if (Validador.vacio(nombreCliente)) {
            return "Ingrese el nombre del cliente.";
        }
        return null;
    }
}
