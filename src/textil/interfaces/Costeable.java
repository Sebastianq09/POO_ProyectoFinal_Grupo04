package textil.interfaces;

import textil.modelo.Talla;

/**
 * Objetos que tienen un costo de producción por talla.
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public interface Costeable {
    double calcularCostoProduccion(Talla talla);
}
