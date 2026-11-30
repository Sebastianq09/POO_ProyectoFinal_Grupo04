package textil.modelo;

/**
 * Polo: costo = tela + costura.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Polo extends ModeloPrenda {

    public static final String TIPO = "Polo";

    public Polo(String codigo, String nombre, Tela telaPrincipal, double[] consumoPorTalla,
            int minutosConfeccion, double precioVenta, double costoCostura, boolean activo) {
        super(codigo, nombre, telaPrincipal, consumoPorTalla, minutosConfeccion, precioVenta, costoCostura, activo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoProduccion(Talla talla) {
        return costoTela(talla) + costoCostura;
    }

    @Override
    public String getDetalleCosto(Talla talla) {
        return String.format("Tela S/ %.2f + Costura S/ %.2f", costoTela(talla), costoCostura);
    }
}
