package textil.modelo;

/**
 * Estados del flujo operativo de un pedido (RF06).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public enum EstadoPedido {
    REGISTRADO("Registrado"),
    CONFIRMADO("Confirmado"),
    EN_CORTE("En Corte"),
    EN_CONFECCION("En Confección"),
    EN_ACABADO("En Acabado"),
    CONTROL_CALIDAD("En Control de Calidad"),
    LISTO_DESPACHO("Listo para Despacho"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String descripcion;

    EstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Un pedido Entregado o Cancelado ya no puede modificarse. */
    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }

    /** Estados en los que el pedido ocupa capacidad de la planta. */
    public boolean ocupaCapacidad() {
        return this != LISTO_DESPACHO && !esFinal();
    }

    /** Estados en los que la tela todavía no se descontó pero está reservada. */
    public boolean reservaTela() {
        return this == REGISTRADO || this == CONFIRMADO;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
