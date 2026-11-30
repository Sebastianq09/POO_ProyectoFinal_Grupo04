package textil.modelo;

import java.time.LocalDate;
import textil.interfaces.Calculable;
import textil.interfaces.Validable;
import textil.util.Fechas;

/**
 * Comprobante de pago (RF07). Clase abstracta: Boleta y Factura definen su
 * serie, su tipo y sus propias validaciones.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public abstract class Comprobante implements Calculable, Validable {

    protected int numero;
    protected LocalDate fecha;
    protected Pedido pedido;
    protected String documentoCliente;
    protected String nombreCliente;

    public Comprobante(Pedido pedido, String documentoCliente, String nombreCliente) {
        this.pedido = pedido;
        this.documentoCliente = documentoCliente == null ? "" : documentoCliente.trim();
        this.nombreCliente = nombreCliente == null ? "" : nombreCliente.trim();
        this.fecha = LocalDate.now();
    }

    public abstract String getTipo();

    public abstract String getSerie();

    public String getNumeroCompleto() {
        return getSerie() + "-" + String.format("%06d", numero);
    }

    @Override
    public double calcularSubtotal() {
        return pedido.calcularSubtotal();
    }

    @Override
    public double calcularIGV() {
        return pedido.calcularIGV();
    }

    @Override
    public double calcularTotal() {
        return pedido.calcularTotal();
    }

    public double getAdelantoDescontado() {
        return Pedido.ADELANTO_PAGADO.equals(pedido.getEstadoAdelanto()) ? pedido.getAdelanto() : 0;
    }

    public double getSaldoAPagar() {
        return Pedido.redondear(calcularTotal() - getAdelantoDescontado());
    }

    /** Texto del comprobante con el detalle de cada concepto. */
    public String generarTexto() {
        StringBuilder sb = new StringBuilder();
        String linea = "--------------------------------------------------------------------------\n";
        sb.append("        CONFECCIONES TEXTILES GAMARRA S.A.C.  -  RUC 20601234567\n");
        sb.append("           Jr. Gamarra 1234, La Victoria, Lima\n");
        sb.append(linea);
        sb.append(String.format("%s ELECTRÓNICA   N° %s%n", getTipo().toUpperCase(), getNumeroCompleto()));
        sb.append("Fecha de emisión : ").append(Fechas.formatear(fecha)).append("\n");
        sb.append(getEtiquetaDocumento()).append(" : ").append(documentoCliente).append("\n");
        sb.append(getEtiquetaNombre()).append(" : ").append(nombreCliente).append("\n");
        sb.append("Pedido           : ").append(pedido.getNumeroTexto())
                .append("  (cliente ").append(pedido.getCliente().getTipo()).append(")\n");
        sb.append(linea);
        sb.append(String.format("%-40s %6s %10s %12s%n", "Concepto", "Cant.", "P. Unit.", "Importe"));
        sb.append(linea);
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            sb.append(String.format("%-40s %6d %10.2f %12.2f%n", recortar(d.getDescripcion(), 40),
                    d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
        }
        double descuento = pedido.calcularDescuento();
        if (descuento > 0) {
            sb.append(String.format("%-40s %6s %10s %12.2f%n",
                    recortar("Descuento: " + pedido.getCliente().descripcionDescuento(), 40), "", "", -descuento));
        }
        int sueltas = pedido.getTotalPrendasSueltas();
        for (int i = 0; i < pedido.getCantidadServicios(); i++) {
            DetalleServicio s = pedido.getServicio(i);
            sb.append(String.format("%-40s %6d %10.2f %12.2f%n", recortar("Servicio: " + s.getServicio().getNombre(), 40),
                    sueltas, s.getPrecioPorPrenda(), s.getSubtotal(sueltas)));
        }
        for (int i = 0; i < pedido.getCantidadPaquetes(); i++) {
            DetallePaquete p = pedido.getPaquete(i);
            sb.append(String.format("%-40s %6d %10.2f %12.2f%n", recortar("Paquete: " + p.getDescripcion(), 40),
                    p.getCantidad(), p.getPrecioPaquete(), p.getSubtotal()));
        }
        sb.append(linea);
        sb.append(String.format("%60s %12.2f%n", "SUBTOTAL (Op. gravada) S/", calcularSubtotal()));
        sb.append(String.format("%60s %12.2f%n", "IGV (18%) S/", calcularIGV()));
        sb.append(String.format("%60s %12.2f%n", "TOTAL S/", calcularTotal()));
        sb.append(String.format("%60s %12.2f%n", "(-) Adelanto pagado S/", getAdelantoDescontado()));
        sb.append(String.format("%60s %12.2f%n", "SALDO A PAGAR S/", getSaldoAPagar()));
        sb.append(linea);
        return sb.toString();
    }

    protected String getEtiquetaDocumento() {
        return "Documento        ";
    }

    protected String getEtiquetaNombre() {
        return "Cliente          ";
    }

    private static String recortar(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public String getDocumentoCliente() {
        return documentoCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }
}
