package textil.modelo;

import java.time.LocalDate;
import textil.interfaces.Calculable;

/**
 * Pedido de producción (RF05, RF06). Contiene arreglos de detalles de prendas,
 * servicios, paquetes y el historial de cambios de estado.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public class Pedido implements Calculable {

    public static final double MERMA = 0.05;
    public static final double PORCENTAJE_ADELANTO = 0.50;
    public static final int MINIMO_PRENDAS = 50;
    public static final int DIAS_MINIMOS_ENTREGA = 7;

    public static final String ADELANTO_PENDIENTE = "Pendiente";
    public static final String ADELANTO_PAGADO = "Pagado";
    public static final String ADELANTO_DEVUELTO = "Devuelto";
    public static final String ADELANTO_RETENIDO = "Retenido";

    private int numero;
    private Cliente cliente;
    private EjecutivoVentas ejecutivo;
    private JefeProduccion jefeProduccion;
    private LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private LocalDate fechaEntregaReal;
    private EstadoPedido estado;

    private DetallePedido[] detalles = new DetallePedido[50];
    private int cantidadDetalles;
    private DetalleServicio[] servicios = new DetalleServicio[10];
    private int cantidadServicios;
    private DetallePaquete[] paquetes = new DetallePaquete[20];
    private int cantidadPaquetes;
    private CambioEstado[] historial = new CambioEstado[30];
    private int cantidadHistorial;

    private double adelanto;
    private String estadoAdelanto = ADELANTO_PENDIENTE;
    private double metrosConsumidos;
    private double metrosMerma;
    private int[] defectuososPendientes = new int[Talla.values().length];
    private int[] defectuososTotales = new int[Talla.values().length];
    private Comprobante comprobante;

    public Pedido(Cliente cliente, EjecutivoVentas ejecutivo, LocalDate fechaEntrega) {
        this.cliente = cliente;
        this.ejecutivo = ejecutivo;
        this.fechaRegistro = LocalDate.now();
        this.fechaEntrega = fechaEntrega;
        this.estado = null; // aún no registrado
    }

    // ------------------------------------------------------------ detalles

    public boolean agregarDetalle(DetallePedido d) {
        if (cantidadDetalles >= detalles.length) {
            return false;
        }
        detalles[cantidadDetalles++] = d;
        return true;
    }

    public boolean agregarServicio(DetalleServicio s) {
        if (cantidadServicios >= servicios.length) {
            return false;
        }
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].getServicio() == s.getServicio()) {
                return false;
            }
        }
        servicios[cantidadServicios++] = s;
        return true;
    }

    public boolean agregarPaquete(DetallePaquete p) {
        if (cantidadPaquetes >= paquetes.length) {
            return false;
        }
        paquetes[cantidadPaquetes++] = p;
        return true;
    }

    public void quitarDetalle(int indice) {
        cantidadDetalles = quitar(detalles, cantidadDetalles, indice);
    }

    public void quitarServicio(int indice) {
        cantidadServicios = quitar(servicios, cantidadServicios, indice);
    }

    public void quitarPaquete(int indice) {
        cantidadPaquetes = quitar(paquetes, cantidadPaquetes, indice);
    }

    /** Elimina un elemento de un arreglo desplazando los siguientes. Devuelve la nueva cantidad. */
    private int quitar(Object[] arreglo, int cantidad, int indice) {
        if (indice < 0 || indice >= cantidad) {
            return cantidad;
        }
        for (int i = indice; i < cantidad - 1; i++) {
            arreglo[i] = arreglo[i + 1];
        }
        arreglo[cantidad - 1] = null;
        return cantidad - 1;
    }

    // ------------------------------------------------------------ cantidades

    public int getTotalPrendasSueltas() {
        int total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].getCantidad();
        }
        return total;
    }

    public int getTotalPrendasPaquetes() {
        int total = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            total += paquetes[i].getTotalPrendas();
        }
        return total;
    }

    public int getTotalPrendas() {
        return getTotalPrendasSueltas() + getTotalPrendasPaquetes();
    }

    /** Prendas de una talla (sueltas y de paquetes), usado en control de calidad. */
    public int getPrendasPorTalla(Talla talla) {
        int total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            if (detalles[i].getTalla() == talla) {
                total += detalles[i].getCantidad();
            }
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getTalla() == talla) {
                total += paquetes[i].getTotalPrendas();
            }
        }
        return total;
    }

    // ------------------------------------------------------------ montos (Calculable)

    public double calcularSubtotalPrendas() {
        double total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].getSubtotal();
        }
        return total;
    }

    /** El descuento depende del tipo de cliente (polimorfismo). */
    public double calcularDescuento() {
        return cliente.calcularDescuento(this);
    }

    public double calcularSubtotalServicios() {
        double total = 0;
        int prendas = getTotalPrendasSueltas();
        for (int i = 0; i < cantidadServicios; i++) {
            total += servicios[i].getSubtotal(prendas);
        }
        return total;
    }

    public double calcularSubtotalPaquetes() {
        double total = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            total += paquetes[i].getSubtotal();
        }
        return total;
    }

    @Override
    public double calcularSubtotal() {
        return redondear(calcularSubtotalPrendas() - calcularDescuento()
                + calcularSubtotalServicios() + calcularSubtotalPaquetes());
    }

    @Override
    public double calcularIGV() {
        return redondear(calcularSubtotal() * TASA_IGV);
    }

    @Override
    public double calcularTotal() {
        return redondear(calcularSubtotal() + calcularIGV());
    }

    public double getMontoAdelantoRequerido() {
        return redondear(calcularTotal() * PORCENTAJE_ADELANTO);
    }

    public double getSaldo() {
        double pagado = ADELANTO_PAGADO.equals(estadoAdelanto) ? adelanto : 0;
        return redondear(calcularTotal() - pagado);
    }

    // ------------------------------------------------------------ costos (para margen)

    public double getCostoPrendas() {
        double total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total += detalles[i].getCostoTotal();
        }
        return total;
    }

    public double getCostoServicios() {
        double total = 0;
        int prendas = getTotalPrendasSueltas();
        for (int i = 0; i < cantidadServicios; i++) {
            total += servicios[i].getCosto(prendas);
        }
        return total;
    }

    public double getCostoPaquetes() {
        double total = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            total += paquetes[i].getCostoTotal();
        }
        return total;
    }

    public double getCostoTotal() {
        return getCostoPrendas() + getCostoServicios() + getCostoPaquetes();
    }

    // ------------------------------------------------------------ reglas

    public boolean tieneServicioLogo() {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].getServicio().isEsLogo()) {
                return true;
            }
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getPaquete().tieneServicioLogo()) {
                return true;
            }
        }
        return false;
    }

    /** true si incluye estampado o bordado: debe pasar por la etapa "En Acabado". */
    public boolean requiereEtapaAcabado() {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].getServicio().isRequiereEtapaAcabado()) {
                return true;
            }
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getPaquete().requiereEtapaAcabado()) {
                return true;
            }
        }
        return false;
    }

    public boolean usaModelo(ModeloPrenda m) {
        for (int i = 0; i < cantidadDetalles; i++) {
            if (detalles[i].getModelo().getCodigo().equals(m.getCodigo())) {
                return true;
            }
        }
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getPaquete().contieneModelo(m)) {
                return true;
            }
        }
        return false;
    }

    public boolean estaVacio() {
        return cantidadDetalles == 0 && cantidadPaquetes == 0;
    }

    public void cambiarEstado(EstadoPedido nuevo, String responsable, String observacion) {
        CambioEstado cambio = new CambioEstado(estado, nuevo, responsable, observacion);
        if (cantidadHistorial >= historial.length) {
            historial = java.util.Arrays.copyOf(historial, historial.length * 2);
        }
        historial[cantidadHistorial++] = cambio;
        estado = nuevo;
    }

    public boolean entregadoATiempo() {
        return estado == EstadoPedido.ENTREGADO && fechaEntregaReal != null
                && !fechaEntregaReal.isAfter(fechaEntrega);
    }

    // ------------------------------------------------------------ defectuosos

    public void registrarDefectuosos(int[] cantidades) {
        for (int i = 0; i < cantidades.length; i++) {
            defectuososPendientes[i] += cantidades[i];
            defectuososTotales[i] += cantidades[i];
        }
    }

    public void reconfeccionarDefectuosos() {
        for (int i = 0; i < defectuososPendientes.length; i++) {
            defectuososPendientes[i] = 0;
        }
    }

    public int getDefectuososPendientes() {
        int total = 0;
        for (int i = 0; i < defectuososPendientes.length; i++) {
            total += defectuososPendientes[i];
        }
        return total;
    }

    public int getDefectuososTotales() {
        int total = 0;
        for (int i = 0; i < defectuososTotales.length; i++) {
            total += defectuososTotales[i];
        }
        return total;
    }

    public int getDefectuososTotales(Talla t) {
        return defectuososTotales[t.ordinal()];
    }

    public int getDefectuososPendientes(Talla t) {
        return defectuososPendientes[t.ordinal()];
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // ------------------------------------------------------------ getters / setters

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getNumeroTexto() {
        return String.format("PED-%05d", numero);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void setEjecutivo(EjecutivoVentas ejecutivo) {
        this.ejecutivo = ejecutivo;
    }

    public EjecutivoVentas getEjecutivo() {
        return ejecutivo;
    }

    public JefeProduccion getJefeProduccion() {
        return jefeProduccion;
    }

    public void setJefeProduccion(JefeProduccion jefeProduccion) {
        this.jefeProduccion = jefeProduccion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public LocalDate getFechaEntregaReal() {
        return fechaEntregaReal;
    }

    public void setFechaEntregaReal(LocalDate fechaEntregaReal) {
        this.fechaEntregaReal = fechaEntregaReal;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public DetallePedido getDetalle(int i) {
        return detalles[i];
    }

    public int getCantidadDetalles() {
        return cantidadDetalles;
    }

    public DetalleServicio getServicio(int i) {
        return servicios[i];
    }

    public int getCantidadServicios() {
        return cantidadServicios;
    }

    public DetallePaquete getPaquete(int i) {
        return paquetes[i];
    }

    public int getCantidadPaquetes() {
        return cantidadPaquetes;
    }

    public CambioEstado getCambio(int i) {
        return historial[i];
    }

    public int getCantidadHistorial() {
        return cantidadHistorial;
    }

    public double getAdelanto() {
        return adelanto;
    }

    public void setAdelanto(double adelanto) {
        this.adelanto = adelanto;
    }

    public String getEstadoAdelanto() {
        return estadoAdelanto;
    }

    public void setEstadoAdelanto(String estadoAdelanto) {
        this.estadoAdelanto = estadoAdelanto;
    }

    public double getMetrosConsumidos() {
        return metrosConsumidos;
    }

    public void setMetrosConsumidos(double metrosConsumidos) {
        this.metrosConsumidos = metrosConsumidos;
    }

    public double getMetrosMerma() {
        return metrosMerma;
    }

    public void setMetrosMerma(double metrosMerma) {
        this.metrosMerma = metrosMerma;
    }

    public Comprobante getComprobante() {
        return comprobante;
    }

    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }

    @Override
    public String toString() {
        return getNumeroTexto() + " - " + cliente.getNombre();
    }
}
