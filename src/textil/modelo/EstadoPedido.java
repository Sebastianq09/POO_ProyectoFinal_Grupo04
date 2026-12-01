package textil.modelo;

/**
 * Estados del flujo operativo de un pedido (RF06).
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

    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }

    public boolean ocupaCapacidad() {
        return this != LISTO_DESPACHO && !esFinal();
    }

    public boolean reservaTela() {
        return this == REGISTRADO || this == CONFIRMADO;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
