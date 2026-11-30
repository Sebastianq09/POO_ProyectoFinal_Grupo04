package textil.gestor;

import java.util.Arrays;
import textil.interfaces.Gestionable;
import textil.modelo.Insumo;
import textil.modelo.ModeloPrenda;
import textil.modelo.Tela;

/**
 * RF02 - Gestión de Modelos de Prendas.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class GestorModelos implements Gestionable<ModeloPrenda> {

    private ModeloPrenda[] modelos = new ModeloPrenda[10];
    private int cantidad = 0;

    @Override
    public String registrar(ModeloPrenda m) {
        String error = m.validar();
        if (error != null) {
            return error;
        }
        if (indice(m.getCodigo()) >= 0) {
            return "Ya existe un modelo con el código " + m.getCodigo() + ".";
        }
        if (cantidad == modelos.length) {
            modelos = Arrays.copyOf(modelos, modelos.length * 2);
        }
        modelos[cantidad++] = m;
        return null;
    }

    @Override
    public String modificar(String codigo, ModeloPrenda nuevo) {
        int i = indice(codigo);
        if (i < 0) {
            return "No se encontró el modelo " + codigo + ".";
        }
        String error = nuevo.validar();
        if (error != null) {
            return error;
        }
        int otro = indice(nuevo.getCodigo());
        if (otro >= 0 && otro != i) {
            return "Ya existe otro modelo con el código " + nuevo.getCodigo() + ".";
        }
        // Los pedidos guardan una copia del precio y del costo, por lo que no se ven afectados.
        // Si el modelo ya tiene pedidos, su código no puede cambiar (se usa en reportes).
        if (Sistema.getInstancia().getPedidos().modeloEnUso(modelos[i])
                && !modelos[i].getCodigo().equalsIgnoreCase(nuevo.getCodigo())) {
            return "El modelo ya tiene pedidos registrados: no puede cambiar su código.";
        }
        // Los paquetes referencian el objeto: pasan a usar la nueva versión del modelo.
        Sistema.getInstancia().getServicios().reemplazarModelo(modelos[i], nuevo);
        modelos[i] = nuevo;
        return null;
    }

    @Override
    public String eliminar(String codigo) {
        int i = indice(codigo);
        if (i < 0) {
            return "No se encontró el modelo " + codigo + ".";
        }
        if (Sistema.getInstancia().getPedidos().modeloEnUso(modelos[i])) {
            return "El modelo tiene pedidos registrados. Cambie su estado a Descontinuado en lugar de eliminarlo.";
        }
        if (Sistema.getInstancia().getServicios().modeloEnPaquete(modelos[i])) {
            return "El modelo forma parte de un paquete promocional. Quítelo del paquete primero.";
        }
        for (int j = i; j < cantidad - 1; j++) {
            modelos[j] = modelos[j + 1];
        }
        modelos[--cantidad] = null;
        return null;
    }

    @Override
    public ModeloPrenda buscar(String codigo) {
        int i = indice(codigo);
        return i >= 0 ? modelos[i] : null;
    }

    @Override
    public ModeloPrenda[] listar() {
        return Arrays.copyOf(modelos, cantidad);
    }

    /** Solo los modelos Activos pueden incluirse en nuevos pedidos. */
    public ModeloPrenda[] listarActivos() {
        ModeloPrenda[] activos = new ModeloPrenda[cantidad];
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            if (modelos[i].isActivo()) {
                activos[n++] = modelos[i];
            }
        }
        return Arrays.copyOf(activos, n);
    }

    public boolean usaTela(Tela t) {
        for (int i = 0; i < cantidad; i++) {
            if (modelos[i].getTelaPrincipal() == t) {
                return true;
            }
        }
        return false;
    }

    public boolean usaInsumo(Insumo ins) {
        for (int i = 0; i < cantidad; i++) {
            if (modelos[i].usaInsumo(ins)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getCantidad() {
        return cantidad;
    }

    private int indice(String codigo) {
        for (int i = 0; i < cantidad; i++) {
            if (modelos[i].getCodigo().equalsIgnoreCase(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
