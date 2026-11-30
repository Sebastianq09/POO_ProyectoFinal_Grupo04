package textil.interfaces;

/**
 * Objetos cuyo monto se calcula: subtotal, IGV y total.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public interface Calculable {
    double TASA_IGV = 0.18;

    double calcularSubtotal();

    double calcularIGV();

    double calcularTotal();
}
