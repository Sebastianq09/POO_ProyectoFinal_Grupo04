package textil.gestor;

import java.time.LocalDate;
import java.util.Arrays;
import textil.modelo.Cliente;
import textil.modelo.Comprobante;
import textil.modelo.DetallePaquete;
import textil.modelo.DetallePedido;
import textil.modelo.EjecutivoVentas;
import textil.modelo.Empleado;
import textil.modelo.EstadoPedido;
import textil.modelo.Insumo;
import textil.modelo.JefeProduccion;
import textil.modelo.ModeloPrenda;
import textil.modelo.PaquetePromocional;
import textil.modelo.Pedido;
import textil.modelo.Talla;
import textil.modelo.Tela;
import textil.util.Fechas;

/**
 * RF05 - Registro de pedidos con validaciones.
 * RF06 - Gestión del estado del pedido e inventario.
 *
 * @author César Sebastian Porras Urbina (registro y validación, RF05) y Williams Isaac Oroya Torres (flujo de estados, RF06) (Grupo 04)
 */
public class GestorPedidos {

    private Pedido[] pedidos = new Pedido[20];
    private int cantidad = 0;
    private int correlativo = 0;
    private int capacidadDiaria = 400; // prendas por día que puede confeccionar la planta

    // ================================================================ RF05: requerimientos

    /** Calcula la tela (con merma) y los insumos que necesita un pedido. */
    public RequerimientoMateriales calcularRequerimiento(Pedido p) {
        GestorInventario inv = Sistema.getInstancia().getInventario();
        RequerimientoMateriales req = new RequerimientoMateriales();
        for (int i = 0; i < p.getCantidadDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            req.agregar(d.getModelo(), d.getTalla(), d.getColor(), d.getCantidad(), inv, Pedido.MERMA);
        }
        for (int i = 0; i < p.getCantidadPaquetes(); i++) {
            DetallePaquete dp = p.getPaquete(i);
            PaquetePromocional paq = dp.getPaquete();
            for (int j = 0; j < paq.getCantidadPrendas(); j++) {
                req.agregar(paq.getPrenda(j), dp.getTalla(), dp.getColor(),
                        paq.getCantidadDePrenda(j) * dp.getCantidad(), inv, Pedido.MERMA);
            }
        }
        return req;
    }

    /** Metros de una tela reservados por pedidos que aún no pasan a corte. */
    public double telaReservada(Tela t, Pedido excluir) {
        double total = 0;
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i] != excluir && pedidos[i].getEstado().reservaTela()) {
                total += calcularRequerimiento(pedidos[i]).getMetros(t);
            }
        }
        return total;
    }

    public double telaReservada(Tela t) {
        return telaReservada(t, null);
    }

    public int insumoReservado(Insumo ins, Pedido excluir) {
        int total = 0;
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i] != excluir && pedidos[i].getEstado().reservaTela()) {
                total += calcularRequerimiento(pedidos[i]).getCantidad(ins);
            }
        }
        return total;
    }

    /** Prendas ya comprometidas en la planta que se entregan hasta la fecha indicada. */
    public int prendasComprometidas(LocalDate hasta, Pedido excluir) {
        int total = 0;
        for (int i = 0; i < cantidad; i++) {
            Pedido p = pedidos[i];
            if (p != excluir && p.getEstado().ocupaCapacidad() && !p.getFechaEntrega().isAfter(hasta)) {
                total += p.getTotalPrendas() + p.getDefectuososPendientes();
            }
        }
        return total;
    }

    public int capacidadDisponible(LocalDate hoy, LocalDate fechaEntrega, Pedido excluir) {
        int dias = Fechas.diasHabiles(hoy, fechaEntrega);
        return capacidadDiaria * dias - prendasComprometidas(fechaEntrega, excluir);
    }

    // ================================================================ RF05: validación

    /**
     * Valida todas las reglas del pedido. Devuelve null si es válido o el mensaje
     * que indica con precisión la causa del rechazo.
     */
    public String validarPedido(Pedido p) {
        LocalDate hoy = LocalDate.now();
        if (p.getCliente() == null) {
            return "Debe seleccionar un cliente.";
        }
        if (p.getFechaEntrega() == null) {
            return "Debe indicar una fecha de entrega válida (dd/mm/aaaa).";
        }
        if (p.estaVacio()) {
            return "El pedido no tiene prendas ni paquetes.";
        }
        for (int i = 0; i < p.getCantidadDetalles(); i++) {
            ModeloPrenda m = p.getDetalle(i).getModelo();
            if (!m.isActivo()) {
                return "El modelo " + m.getNombre() + " está Descontinuado y no puede incluirse en nuevos pedidos.";
            }
        }
        for (int i = 0; i < p.getCantidadPaquetes(); i++) {
            if (!p.getPaquete(i).getPaquete().estaDisponible()) {
                return "El paquete " + p.getPaquete(i).getPaquete().getNombre()
                        + " contiene un modelo Descontinuado.";
            }
        }
        // (d) mínimo de prendas y plazo de entrega
        if (p.getTotalPrendas() < Pedido.MINIMO_PRENDAS) {
            return "El pedido debe tener como mínimo " + Pedido.MINIMO_PRENDAS + " prendas (tiene "
                    + p.getTotalPrendas() + ").";
        }
        LocalDate minima = hoy.plusDays(Pedido.DIAS_MINIMOS_ENTREGA);
        if (p.getFechaEntrega().isBefore(minima)) {
            return "La fecha de entrega debe ser de al menos " + Pedido.DIAS_MINIMOS_ENTREGA
                    + " días (desde el " + Fechas.formatear(minima) + ").";
        }
        RequerimientoMateriales req = calcularRequerimiento(p);
        if (req.getError() != null) {
            return req.getError();
        }
        // (a) tela suficiente: consumo por talla x cantidad + 5% de merma
        for (int i = 0; i < req.getCantidadTelas(); i++) {
            Tela t = req.getTela(i);
            double disponible = t.getMetrosStock() - telaReservada(t, p);
            if (req.getMetros(i) > disponible + 0.0001) {
                return String.format("Faltan %.1f m de %s (requeridos %.1f m incluyendo 5%% de merma; "
                        + "disponibles %.1f m).", req.getMetros(i) - Math.max(disponible, 0), t.getDescripcion(),
                        req.getMetros(i), Math.max(disponible, 0));
            }
        }
        // (b) insumos suficientes
        for (int i = 0; i < req.getCantidadInsumos(); i++) {
            Insumo ins = req.getInsumo(i);
            int disponible = ins.getStock() - insumoReservado(ins, p);
            if (req.getCantidadInsumo(i) > disponible) {
                return "Faltan " + (req.getCantidadInsumo(i) - Math.max(disponible, 0)) + " " + ins.getUnidad()
                        + " de " + ins.getNombre() + " (requeridos " + req.getCantidadInsumo(i)
                        + ", disponibles " + Math.max(disponible, 0) + ").";
            }
        }
        // (c) capacidad de la planta
        int dias = Fechas.diasHabiles(hoy, p.getFechaEntrega());
        int capacidad = capacidadDisponible(hoy, p.getFechaEntrega(), p);
        if (p.getTotalPrendas() > capacidad) {
            return "La planta no puede cumplir la fecha: hasta el " + Fechas.formatear(p.getFechaEntrega())
                    + " hay " + dias + " días hábiles x " + capacidadDiaria + " prendas/día, menos "
                    + prendasComprometidas(p.getFechaEntrega(), p) + " prendas ya comprometidas = "
                    + Math.max(capacidad, 0) + " prendas disponibles; el pedido requiere " + p.getTotalPrendas() + ".";
        }
        return null;
    }

    /** Registra el pedido en estado "Registrado" solo si cumple todas las validaciones. */
    public String registrar(Pedido p) {
        String error = validarPedido(p);
        if (error != null) {
            return error;
        }
        guardar(p);
        p.cambiarEstado(EstadoPedido.REGISTRADO, p.getEjecutivo().getNombreCompleto(), "Pedido registrado");
        return null;
    }

    /** Asigna el número correlativo y agrega el pedido al arreglo (sin validar). */
    void guardar(Pedido p) {
        p.setNumero(++correlativo);
        if (cantidad == pedidos.length) {
            pedidos = Arrays.copyOf(pedidos, pedidos.length * 2);
        }
        pedidos[cantidad++] = p;
    }

    // ================================================================ RF06: flujo de estados

    private String verificarEstado(Pedido p, EstadoPedido esperado) {
        if (p.getEstado().esFinal()) {
            return "El pedido " + p.getNumeroTexto() + " está " + p.getEstado() + " y ya no puede modificarse.";
        }
        if (p.getEstado() != esperado) {
            return "El pedido debe estar en estado «" + esperado + "» (estado actual: «" + p.getEstado() + "»).";
        }
        return null;
    }

    /** Confirmación: el Ejecutivo registra el pago del adelanto del 50%. */
    public String confirmar(Pedido p, double monto, Empleado responsable) {
        String error = verificarEstado(p, EstadoPedido.REGISTRADO);
        if (error != null) {
            return error;
        }
        double requerido = p.getMontoAdelantoRequerido();
        if (monto + 0.001 < requerido) {
            return String.format("El adelanto debe ser al menos el 50%% del total: S/ %.2f.", requerido);
        }
        if (monto > p.calcularTotal()) {
            return "El adelanto no puede superar el total del pedido.";
        }
        p.setAdelanto(Pedido.redondear(monto));
        p.setEstadoAdelanto(Pedido.ADELANTO_PAGADO);
        p.cambiarEstado(EstadoPedido.CONFIRMADO, responsable.getNombreCompleto(),
                String.format("Adelanto pagado: S/ %.2f", monto));
        return null;
    }

    /** Corte: se descuentan la tela (con merma) y los insumos del inventario. */
    public String iniciarCorte(Pedido p, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.CONFIRMADO);
        if (error != null) {
            return error;
        }
        RequerimientoMateriales req = calcularRequerimiento(p);
        if (req.getError() != null) {
            return req.getError();
        }
        for (int i = 0; i < req.getCantidadTelas(); i++) {
            Tela t = req.getTela(i);
            if (req.getMetros(i) > t.getMetrosStock() + 0.0001) {
                return String.format("No se puede iniciar el corte: faltan %.1f m de %s.",
                        req.getMetros(i) - t.getMetrosStock(), t.getDescripcion());
            }
        }
        for (int i = 0; i < req.getCantidadInsumos(); i++) {
            Insumo ins = req.getInsumo(i);
            if (req.getCantidadInsumo(i) > ins.getStock()) {
                return "No se puede iniciar el corte: faltan " + (req.getCantidadInsumo(i) - ins.getStock())
                        + " " + ins.getUnidad() + " de " + ins.getNombre() + ".";
            }
        }
        for (int i = 0; i < req.getCantidadTelas(); i++) {
            req.getTela(i).descontar(req.getMetros(i));
        }
        for (int i = 0; i < req.getCantidadInsumos(); i++) {
            req.getInsumo(i).descontar(req.getCantidadInsumo(i));
        }
        p.setMetrosConsumidos(Pedido.redondear(req.getMetrosTotales()));
        p.setMetrosMerma(Pedido.redondear(req.getMermaTotal()));
        p.setJefeProduccion(jefe);
        p.cambiarEstado(EstadoPedido.EN_CORTE, jefe.getNombreCompleto(),
                String.format("Inicio de corte. Tela descontada: %.2f m (merma %.2f m)",
                        req.getMetrosTotales(), req.getMermaTotal()));
        return null;
    }

    public String iniciarConfeccion(Pedido p, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.EN_CORTE);
        if (error != null) {
            return error;
        }
        p.cambiarEstado(EstadoPedido.EN_CONFECCION, jefe.getNombreCompleto(), "Corte terminado, inicia confección");
        return null;
    }

    /** Fin de confección: pasa a "En Acabado" si incluye estampado/bordado, si no a control de calidad. */
    public String terminarConfeccion(Pedido p, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.EN_CONFECCION);
        if (error != null) {
            return error;
        }
        if (p.requiereEtapaAcabado()) {
            p.cambiarEstado(EstadoPedido.EN_ACABADO, jefe.getNombreCompleto(), "Confección terminada, pasa a acabado");
        } else {
            p.cambiarEstado(EstadoPedido.CONTROL_CALIDAD, jefe.getNombreCompleto(),
                    "Confección terminada, pasa a control de calidad");
        }
        return null;
    }

    public String terminarAcabado(Pedido p, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.EN_ACABADO);
        if (error != null) {
            return error;
        }
        p.cambiarEstado(EstadoPedido.CONTROL_CALIDAD, jefe.getNombreCompleto(),
                "Acabado terminado, pasa a control de calidad");
        return null;
    }

    /**
     * Control de calidad: registra las prendas defectuosas por talla.
     * Si no hay defectuosas (ni pendientes de reconfección) el pedido pasa a "Listo para Despacho".
     */
    public String registrarControlCalidad(Pedido p, int[] defectuosas, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.CONTROL_CALIDAD);
        if (error != null) {
            return error;
        }
        int total = 0;
        for (int i = 0; i < defectuosas.length; i++) {
            Talla t = Talla.values()[i];
            if (defectuosas[i] < 0) {
                return "La cantidad de defectuosas no puede ser negativa.";
            }
            if (defectuosas[i] > p.getPrendasPorTalla(t)) {
                return "La talla " + t + " solo tiene " + p.getPrendasPorTalla(t) + " prendas en el pedido.";
            }
            total += defectuosas[i];
        }
        if (total == 0) {
            if (p.getDefectuososPendientes() > 0) {
                return "Hay " + p.getDefectuososPendientes()
                        + " prendas defectuosas pendientes. Registre primero su reconfección.";
            }
            p.cambiarEstado(EstadoPedido.LISTO_DESPACHO, jefe.getNombreCompleto(),
                    "Control de calidad aprobado: todas las prendas conformes");
            return null;
        }
        p.registrarDefectuosos(defectuosas);
        StringBuilder obs = new StringBuilder("Defectuosas: ");
        for (int i = 0; i < defectuosas.length; i++) {
            if (defectuosas[i] > 0) {
                obs.append(Talla.values()[i]).append("=").append(defectuosas[i]).append(" ");
            }
        }
        obs.append("(deben volver a confeccionarse)");
        p.cambiarEstado(EstadoPedido.CONTROL_CALIDAD, jefe.getNombreCompleto(), obs.toString());
        return null;
    }

    /** Las prendas defectuosas se vuelven a confeccionar (con la tela de merma reservada). */
    public String reconfeccionarDefectuosos(Pedido p, JefeProduccion jefe) {
        String error = verificarEstado(p, EstadoPedido.CONTROL_CALIDAD);
        if (error != null) {
            return error;
        }
        if (p.getDefectuososPendientes() == 0) {
            return "El pedido no tiene prendas defectuosas pendientes.";
        }
        int n = p.getDefectuososPendientes();
        p.reconfeccionarDefectuosos();
        p.cambiarEstado(EstadoPedido.CONTROL_CALIDAD, jefe.getNombreCompleto(),
                n + " prendas reconfeccionadas, pendientes de nueva revisión");
        return null;
    }

    /** Despacho: se emite el comprobante y el pedido pasa a "Entregado". */
    public String despachar(Pedido p, Comprobante comprobante, Empleado responsable) {
        String error = verificarEstado(p, EstadoPedido.LISTO_DESPACHO);
        if (error != null) {
            return error;
        }
        error = comprobante.validar();
        if (error != null) {
            return error;
        }
        Sistema.getInstancia().getComprobantes().registrar(comprobante);
        p.setComprobante(comprobante);
        p.setFechaEntregaReal(LocalDate.now());
        p.cambiarEstado(EstadoPedido.ENTREGADO, responsable.getNombreCompleto(),
                "Despachado con " + comprobante.getTipo() + " " + comprobante.getNumeroCompleto());
        return null;
    }

    /** Cancelación: antes del corte se devuelve el adelanto; después queda retenido. */
    public String cancelar(Pedido p, Empleado responsable, String motivo) {
        if (p.getEstado().esFinal()) {
            return "El pedido " + p.getNumeroTexto() + " está " + p.getEstado() + " y ya no puede modificarse.";
        }
        String obs;
        boolean antesDelCorte = p.getEstado() == EstadoPedido.REGISTRADO || p.getEstado() == EstadoPedido.CONFIRMADO;
        if (Pedido.ADELANTO_PAGADO.equals(p.getEstadoAdelanto())) {
            if (antesDelCorte) {
                p.setEstadoAdelanto(Pedido.ADELANTO_DEVUELTO);
                obs = String.format("Cancelado antes del corte. Se devuelve el adelanto de S/ %.2f", p.getAdelanto());
            } else {
                p.setEstadoAdelanto(Pedido.ADELANTO_RETENIDO);
                obs = String.format("Cancelado después del corte. Adelanto retenido: S/ %.2f", p.getAdelanto());
            }
        } else {
            obs = "Cancelado (sin adelanto pagado)";
        }
        if (motivo != null && !motivo.trim().isEmpty()) {
            obs += ". Motivo: " + motivo.trim();
        }
        p.cambiarEstado(EstadoPedido.CANCELADO, responsable.getNombreCompleto(), obs);
        return null;
    }

    // ================================================================ consultas

    public Pedido buscar(int numero) {
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i].getNumero() == numero) {
                return pedidos[i];
            }
        }
        return null;
    }

    public Pedido[] listar() {
        return Arrays.copyOf(pedidos, cantidad);
    }

    public Pedido[] listarPorEstado(EstadoPedido estado) {
        Pedido[] r = new Pedido[cantidad];
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i].getEstado() == estado) {
                r[n++] = pedidos[i];
            }
        }
        return Arrays.copyOf(r, n);
    }

    public boolean modeloEnUso(ModeloPrenda m) {
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i].usaModelo(m)) {
                return true;
            }
        }
        return false;
    }

    public boolean clienteTienePedidos(Cliente c) {
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i].getCliente() == c) {
                return true;
            }
        }
        return false;
    }

    public void reemplazarCliente(Cliente anterior, Cliente nuevo) {
        for (int i = 0; i < cantidad; i++) {
            if (pedidos[i].getCliente() == anterior) {
                pedidos[i].setCliente(nuevo);
            }
        }
    }

    public void reemplazarEmpleado(Empleado anterior, Empleado nuevo) {
        for (int i = 0; i < cantidad; i++) {
            // si el empleado cambió de rol, el pedido conserva la referencia histórica
            if (pedidos[i].getEjecutivo() == anterior && nuevo instanceof EjecutivoVentas) {
                pedidos[i].setEjecutivo((EjecutivoVentas) nuevo);
            }
            if (pedidos[i].getJefeProduccion() == anterior && nuevo instanceof JefeProduccion) {
                pedidos[i].setJefeProduccion((JefeProduccion) nuevo);
            }
        }
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getCapacidadDiaria() {
        return capacidadDiaria;
    }

    public void setCapacidadDiaria(int capacidadDiaria) {
        this.capacidadDiaria = capacidadDiaria;
    }
}
