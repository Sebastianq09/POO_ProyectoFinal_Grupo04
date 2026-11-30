package textil.interfaces;

import textil.modelo.Pedido;

/**
 * Objetos que otorgan un descuento sobre un pedido.
 * Cada tipo de cliente lo calcula de forma distinta (polimorfismo).
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public interface Descontable {
    double calcularDescuento(Pedido pedido);

    String descripcionDescuento();
}
