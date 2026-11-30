package textil.modelo;

/**
 * Casaca: costo = tela + costura + forro + avíos (cierres y broches).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Casaca extends ModeloPrenda {

    public static final String TIPO = "Casaca";

    private double costoForro;
    private double costoAvios;

    public Casaca(String codigo, String nombre, Tela telaPrincipal, double[] consumoPorTalla,
            int minutosConfeccion, double precioVenta, double costoCostura, boolean activo,
            double costoForro, double costoAvios) {
        super(codigo, nombre, telaPrincipal, consumoPorTalla, minutosConfeccion, precioVenta, costoCostura, activo);
        this.costoForro = costoForro;
        this.costoAvios = costoAvios;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoProduccion(Talla talla) {
        return costoTela(talla) + costoCostura + costoForro + costoAvios;
    }

    @Override
    public String getDetalleCosto(Talla talla) {
        return String.format("Tela S/ %.2f + Costura S/ %.2f + Forro S/ %.2f + Avíos S/ %.2f",
                costoTela(talla), costoCostura, costoForro, costoAvios);
    }

    @Override
    public String validar() {
        if (costoForro < 0 || costoAvios < 0) {
            return "Los costos de forro y avíos no pueden ser negativos.";
        }
        return super.validar();
    }

    public double getCostoForro() {
        return costoForro;
    }

    public double getCostoAvios() {
        return costoAvios;
    }
}
