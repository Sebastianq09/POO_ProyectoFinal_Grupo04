package textil.gestor;

/**
 * Resultado de un reporte: columnas, filas y un resumen con totales.
 * La GUI lo muestra en un JTable.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class TablaReporte {

    private String[] columnas;
    private Object[][] filas;
    private int cantidadFilas;
    private String resumen = "";

    public TablaReporte(String[] columnas, int capacidad) {
        this.columnas = columnas;
        this.filas = new Object[Math.max(capacidad, 1)][];
    }

    public void agregarFila(Object[] fila) {
        if (cantidadFilas == filas.length) {
            filas = java.util.Arrays.copyOf(filas, filas.length * 2);
        }
        filas[cantidadFilas++] = fila;
    }

    public String[] getColumnas() {
        return columnas;
    }

    public Object[][] getFilas() {
        return java.util.Arrays.copyOf(filas, cantidadFilas);
    }

    public int getCantidadFilas() {
        return cantidadFilas;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }
}
