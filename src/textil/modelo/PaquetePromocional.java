package textil.modelo;

import textil.interfaces.Costeable;
import textil.interfaces.Validable;
import textil.util.Validador;

/**
 * Paquete promocional (ej. Uniforme Escolar Completo). Se compone de prendas y
 * servicios existentes (agregación) y tiene un precio promocional cerrado (RF04).
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class PaquetePromocional implements Costeable, Validable {

    public static final int MAX_ELEMENTOS = 10;

    private String codigo;
    private String nombre;
    private double precioPromocional;
    private ModeloPrenda[] prendas;
    private int[] cantidades;
    private int cantidadPrendas;
    private ServicioAcabado[] servicios;
    private int cantidadServicios;

    public PaquetePromocional(String codigo, String nombre, double precioPromocional) {
        this.codigo = codigo == null ? "" : codigo.trim().toUpperCase();
        this.nombre = nombre == null ? "" : nombre.trim();
        this.precioPromocional = precioPromocional;
        this.prendas = new ModeloPrenda[MAX_ELEMENTOS];
        this.cantidades = new int[MAX_ELEMENTOS];
        this.servicios = new ServicioAcabado[MAX_ELEMENTOS];
    }

    public boolean agregarPrenda(ModeloPrenda modelo, int cantidad) {
        if (modelo == null || cantidad <= 0) {
            return false;
        }
        for (int i = 0; i < cantidadPrendas; i++) {
            if (prendas[i] == modelo) {
                cantidades[i] += cantidad;
                return true;
            }
        }
        if (cantidadPrendas >= MAX_ELEMENTOS) {
            return false;
        }
        prendas[cantidadPrendas] = modelo;
        cantidades[cantidadPrendas] = cantidad;
        cantidadPrendas++;
        return true;
    }

    public boolean agregarServicio(ServicioAcabado servicio) {
        if (servicio == null || cantidadServicios >= MAX_ELEMENTOS) {
            return false;
        }
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i] == servicio) {
                return false;
            }
        }
        servicios[cantidadServicios++] = servicio;
        return true;
    }

    /** Número de prendas que contiene un paquete. */
    public int getPrendasPorPaquete() {
        int total = 0;
        for (int i = 0; i < cantidadPrendas; i++) {
            total += cantidades[i];
        }
        return total;
    }

    /** Precio que tendría el paquete si se comprara cada elemento por separado. */
    public double getPrecioRegular() {
        double total = 0;
        for (int i = 0; i < cantidadPrendas; i++) {
            total += prendas[i].getPrecioVenta() * cantidades[i];
        }
        for (int i = 0; i < cantidadServicios; i++) {
            total += servicios[i].getPrecioPorPrenda() * getPrendasPorPaquete();
        }
        return total;
    }

    /** Costo de producción de un paquete en la talla indicada (usa el polimorfismo de las prendas). */
    @Override
    public double calcularCostoProduccion(Talla talla) {
        double costo = 0;
        for (int i = 0; i < cantidadPrendas; i++) {
            costo += prendas[i].calcularCostoProduccion(talla) * cantidades[i];
        }
        for (int i = 0; i < cantidadServicios; i++) {
            costo += servicios[i].getCostoPorPrenda() * getPrendasPorPaquete();
        }
        return costo;
    }

    public boolean tieneServicioLogo() {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].isEsLogo()) {
                return true;
            }
        }
        return false;
    }

    public boolean requiereEtapaAcabado() {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].isRequiereEtapaAcabado()) {
                return true;
            }
        }
        return false;
    }

    public boolean contieneModelo(ModeloPrenda m) {
        for (int i = 0; i < cantidadPrendas; i++) {
            if (prendas[i] == m) {
                return true;
            }
        }
        return false;
    }

    /** Cuando se modifica un modelo, el paquete pasa a referenciar la nueva versión. */
    public void reemplazarPrenda(ModeloPrenda anterior, ModeloPrenda nuevo) {
        for (int i = 0; i < cantidadPrendas; i++) {
            if (prendas[i] == anterior) {
                prendas[i] = nuevo;
            }
        }
    }

    public boolean contieneServicio(ServicioAcabado s) {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i] == s) {
                return true;
            }
        }
        return false;
    }

    /** Un paquete solo puede venderse si todas sus prendas siguen activas. */
    public boolean estaDisponible() {
        for (int i = 0; i < cantidadPrendas; i++) {
            if (!prendas[i].isActivo()) {
                return false;
            }
        }
        return true;
    }

    public String getContenido() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidadPrendas; i++) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(cantidades[i]).append(" x ").append(prendas[i].getNombre());
        }
        for (int i = 0; i < cantidadServicios; i++) {
            sb.append(" + ").append(servicios[i].getNombre());
        }
        return sb.toString();
    }

    @Override
    public String validar() {
        if (Validador.vacio(codigo)) {
            return "El código del paquete es obligatorio.";
        }
        if (Validador.vacio(nombre)) {
            return "El nombre del paquete es obligatorio.";
        }
        if (cantidadPrendas == 0) {
            return "El paquete debe incluir al menos una prenda.";
        }
        if (precioPromocional <= 0) {
            return "El precio promocional debe ser mayor a cero.";
        }
        if (precioPromocional >= getPrecioRegular()) {
            return String.format("El precio promocional debe ser menor al precio regular (S/ %.2f).",
                    getPrecioRegular());
        }
        return null;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioPromocional() {
        return precioPromocional;
    }

    public ModeloPrenda getPrenda(int i) {
        return prendas[i];
    }

    public int getCantidadDePrenda(int i) {
        return cantidades[i];
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public ServicioAcabado getServicio(int i) {
        return servicios[i];
    }

    public int getCantidadServicios() {
        return cantidadServicios;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + String.format(" (S/ %.2f)", precioPromocional);
    }
}
