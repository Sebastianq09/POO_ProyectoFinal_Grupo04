package textil.gestor;

import java.util.Arrays;
import textil.modelo.ModeloPrenda;
import textil.modelo.PaquetePromocional;
import textil.modelo.ServicioAcabado;

/**
 * RF04 - Servicios de acabado y paquetes promocionales.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class GestorServicios {

    private ServicioAcabado[] servicios = new ServicioAcabado[10];
    private int cantidadServicios = 0;
    private PaquetePromocional[] paquetes = new PaquetePromocional[10];
    private int cantidadPaquetes = 0;

    // ================================================================ SERVICIOS

    public String registrarServicio(ServicioAcabado s) {
        String error = s.validar();
        if (error != null) {
            return error;
        }
        if (buscarServicio(s.getCodigo()) != null) {
            return "Ya existe un servicio con el código " + s.getCodigo() + ".";
        }
        if (cantidadServicios == servicios.length) {
            servicios = Arrays.copyOf(servicios, servicios.length * 2);
        }
        servicios[cantidadServicios++] = s;
        return null;
    }

    public String modificarServicio(String codigo, ServicioAcabado datos) {
        ServicioAcabado s = buscarServicio(codigo);
        if (s == null) {
            return "No se encontró el servicio " + codigo + ".";
        }
        String error = datos.validar();
        if (error != null) {
            return error;
        }
        s.actualizarDatos(datos);
        return null;
    }

    public String eliminarServicio(String codigo) {
        int i = -1;
        for (int j = 0; j < cantidadServicios; j++) {
            if (servicios[j].getCodigo().equalsIgnoreCase(codigo)) {
                i = j;
            }
        }
        if (i < 0) {
            return "No se encontró el servicio " + codigo + ".";
        }
        for (int j = 0; j < cantidadPaquetes; j++) {
            if (paquetes[j].contieneServicio(servicios[i])) {
                return "No se puede eliminar: el servicio forma parte del paquete " + paquetes[j].getNombre() + ".";
            }
        }
        for (int j = i; j < cantidadServicios - 1; j++) {
            servicios[j] = servicios[j + 1];
        }
        servicios[--cantidadServicios] = null;
        return null;
    }

    public ServicioAcabado buscarServicio(String codigo) {
        for (int i = 0; i < cantidadServicios; i++) {
            if (servicios[i].getCodigo().equalsIgnoreCase(codigo)) {
                return servicios[i];
            }
        }
        return null;
    }

    public ServicioAcabado[] listarServicios() {
        return Arrays.copyOf(servicios, cantidadServicios);
    }

    // ================================================================ PAQUETES

    public String registrarPaquete(PaquetePromocional p) {
        String error = p.validar();
        if (error != null) {
            return error;
        }
        if (buscarPaquete(p.getCodigo()) != null) {
            return "Ya existe un paquete con el código " + p.getCodigo() + ".";
        }
        if (cantidadPaquetes == paquetes.length) {
            paquetes = Arrays.copyOf(paquetes, paquetes.length * 2);
        }
        paquetes[cantidadPaquetes++] = p;
        return null;
    }

    public String modificarPaquete(String codigo, PaquetePromocional nuevo) {
        int i = indicePaquete(codigo);
        if (i < 0) {
            return "No se encontró el paquete " + codigo + ".";
        }
        String error = nuevo.validar();
        if (error != null) {
            return error;
        }
        PaquetePromocional otro = buscarPaquete(nuevo.getCodigo());
        if (otro != null && otro != paquetes[i]) {
            return "Ya existe otro paquete con el código " + nuevo.getCodigo() + ".";
        }
        paquetes[i] = nuevo; // los pedidos ya registrados guardan su propio precio
        return null;
    }

    public String eliminarPaquete(String codigo) {
        int i = indicePaquete(codigo);
        if (i < 0) {
            return "No se encontró el paquete " + codigo + ".";
        }
        for (int j = i; j < cantidadPaquetes - 1; j++) {
            paquetes[j] = paquetes[j + 1];
        }
        paquetes[--cantidadPaquetes] = null;
        return null;
    }

    public PaquetePromocional buscarPaquete(String codigo) {
        int i = indicePaquete(codigo);
        return i >= 0 ? paquetes[i] : null;
    }

    public PaquetePromocional[] listarPaquetes() {
        return Arrays.copyOf(paquetes, cantidadPaquetes);
    }

    /** Paquetes cuyas prendas están todas activas. */
    public PaquetePromocional[] listarPaquetesDisponibles() {
        PaquetePromocional[] r = new PaquetePromocional[cantidadPaquetes];
        int n = 0;
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].estaDisponible()) {
                r[n++] = paquetes[i];
            }
        }
        return Arrays.copyOf(r, n);
    }

    public boolean modeloEnPaquete(ModeloPrenda m) {
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].contieneModelo(m)) {
                return true;
            }
        }
        return false;
    }

    public void reemplazarModelo(ModeloPrenda anterior, ModeloPrenda nuevo) {
        for (int i = 0; i < cantidadPaquetes; i++) {
            paquetes[i].reemplazarPrenda(anterior, nuevo);
        }
    }

    private int indicePaquete(String codigo) {
        for (int i = 0; i < cantidadPaquetes; i++) {
            if (paquetes[i].getCodigo().equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
