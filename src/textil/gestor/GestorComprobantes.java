package textil.gestor;

import java.util.Arrays;
import textil.modelo.Boleta;
import textil.modelo.Comprobante;
import textil.modelo.Factura;

/**
 * RF07 - Almacena los comprobantes emitidos y asigna su número correlativo por serie.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class GestorComprobantes {

    private Comprobante[] comprobantes = new Comprobante[20];
    private int cantidad = 0;
    private int correlativoBoleta = 0;
    private int correlativoFactura = 0;

    public void registrar(Comprobante c) {
        if (c instanceof Factura) {
            c.setNumero(++correlativoFactura);
        } else if (c instanceof Boleta) {
            c.setNumero(++correlativoBoleta);
        }
        if (cantidad == comprobantes.length) {
            comprobantes = Arrays.copyOf(comprobantes, comprobantes.length * 2);
        }
        comprobantes[cantidad++] = c;
    }

    public Comprobante[] listar() {
        return Arrays.copyOf(comprobantes, cantidad);
    }

    public int getCantidad() {
        return cantidad;
    }
}
