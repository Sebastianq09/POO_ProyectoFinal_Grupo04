package textil.modelo;

import textil.util.Validador;

/**
 * Factura: el sistema exige RUC y razón social (RF07).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class Factura extends Comprobante {

    public static final String TIPO = "Factura";

    public Factura(Pedido pedido, String ruc, String razonSocial) {
        super(pedido, ruc, razonSocial);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getSerie() {
        return "F001";
    }

    @Override
    public String validar() {
        if (!Validador.esRuc(documentoCliente)) {
            return "Para emitir una Factura se requiere un RUC válido (11 dígitos, inicia en 10 o 20).";
        }
        if (Validador.vacio(nombreCliente)) {
            return "Para emitir una Factura se requiere la razón social.";
        }
        return null;
    }

    @Override
    protected String getEtiquetaDocumento() {
        return "RUC              ";
    }

    @Override
    protected String getEtiquetaNombre() {
        return "Razón social     ";
    }
}
