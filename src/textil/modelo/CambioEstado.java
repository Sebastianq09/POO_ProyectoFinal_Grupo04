package textil.modelo;

import java.time.LocalDateTime;

/**
 * Registro histórico de un cambio de estado del pedido.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class CambioEstado {

    private LocalDateTime fechaHora;
    private EstadoPedido estadoAnterior;
    private EstadoPedido estadoNuevo;
    private String responsable;
    private String observacion;

    public CambioEstado(EstadoPedido estadoAnterior, EstadoPedido estadoNuevo, String responsable, String observacion) {
        this.fechaHora = LocalDateTime.now();
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.responsable = responsable;
        this.observacion = observacion;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoPedido getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoPedido getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getResponsable() {
        return responsable;
    }

    public String getObservacion() {
        return observacion;
    }
}
