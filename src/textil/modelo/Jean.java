package textil.modelo;

/**
 * Jean: costo = tela + costura + proceso de lavado.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Jean extends ModeloPrenda {

    public static final String TIPO = "Jean";

    private double costoLavado;

    public Jean(String codigo, String nombre, Tela telaPrincipal, double[] consumoPorTalla,
            int minutosConfeccion, double precioVenta, double costoCostura, boolean activo, double costoLavado) {
        super(codigo, nombre, telaPrincipal, consumoPorTalla, minutosConfeccion, precioVenta, costoCostura, activo);
        this.costoLavado = costoLavado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoProduccion(Talla talla) {
        return costoTela(talla) + costoCostura + costoLavado;
    }

    @Override
    public String getDetalleCosto(Talla talla) {
        return String.format("Tela S/ %.2f + Costura S/ %.2f + Lavado S/ %.2f",
                costoTela(talla), costoCostura, costoLavado);
    }

    @Override
    public String validar() {
        if (costoLavado < 0) {
            return "El costo de lavado no puede ser negativo.";
        }
        return super.validar();
    }

    public double getCostoLavado() {
        return costoLavado;
    }
}
