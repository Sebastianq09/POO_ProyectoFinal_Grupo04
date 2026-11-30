package textil.gestor;

import java.time.LocalDate;
import textil.modelo.DetallePaquete;
import textil.modelo.DetallePedido;
import textil.modelo.EjecutivoVentas;
import textil.modelo.Empleado;
import textil.modelo.EstadoPedido;
import textil.modelo.Insumo;
import textil.modelo.JefeProduccion;
import textil.modelo.ModeloPrenda;
import textil.modelo.PaquetePromocional;
import textil.modelo.Pedido;
import textil.modelo.Talla;
import textil.modelo.Tela;
import textil.util.Fechas;

/**
 * RF08 - Reportes gerenciales generados a partir de los arreglos de objetos.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public class GestorReportes {

    private Sistema sistema() {
        return Sistema.getInstancia();
    }

    private static String dinero(double v) {
        return String.format("%,.2f", v);
    }

    private static String metros(double v) {
        return String.format("%,.2f", v);
    }

    // =========================================================== 1. Producción

    /** Prendas producidas/pedidas por modelo, talla y color (pedidos no cancelados). */
    public TablaReporte reporteProduccion(LocalDate desde, LocalDate hasta) {
        // arreglos paralelos para agrupar por (modelo, talla, color)
        ModeloPrenda[] modelos = new ModeloPrenda[100];
        Talla[] tallas = new Talla[100];
        String[] colores = new String[100];
        int[] cantidades = new int[100];
        int n = 0;

        Pedido[] pedidos = sistema().getPedidos().listar();
        for (int i = 0; i < pedidos.length; i++) {
            Pedido p = pedidos[i];
            if (p.getEstado() == EstadoPedido.CANCELADO || !Fechas.enRango(p.getFechaRegistro(), desde, hasta)) {
                continue;
            }
            for (int j = 0; j < p.getCantidadDetalles(); j++) {
                DetallePedido d = p.getDetalle(j);
                n = acumular(modelos, tallas, colores, cantidades, n, d.getModelo(), d.getTalla(), d.getColor(),
                        d.getCantidad());
            }
            for (int j = 0; j < p.getCantidadPaquetes(); j++) {
                DetallePaquete dp = p.getPaquete(j);
                PaquetePromocional paq = dp.getPaquete();
                for (int k = 0; k < paq.getCantidadPrendas(); k++) {
                    n = acumular(modelos, tallas, colores, cantidades, n, paq.getPrenda(k), dp.getTalla(),
                            dp.getColor(), paq.getCantidadDePrenda(k) * dp.getCantidad());
                }
            }
        }
        // ordenar por código de modelo y talla (burbuja)
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                int cmp = modelos[j].getCodigo().compareTo(modelos[j + 1].getCodigo());
                if (cmp > 0 || (cmp == 0 && tallas[j].ordinal() > tallas[j + 1].ordinal())) {
                    ModeloPrenda m = modelos[j]; modelos[j] = modelos[j + 1]; modelos[j + 1] = m;
                    Talla t = tallas[j]; tallas[j] = tallas[j + 1]; tallas[j + 1] = t;
                    String c = colores[j]; colores[j] = colores[j + 1]; colores[j + 1] = c;
                    int q = cantidades[j]; cantidades[j] = cantidades[j + 1]; cantidades[j + 1] = q;
                }
            }
        }
        TablaReporte r = new TablaReporte(new String[]{"Código", "Modelo", "Tipo", "Talla", "Color", "Cantidad"}, n + 1);
        int total = 0;
        for (int i = 0; i < n; i++) {
            r.agregarFila(new Object[]{modelos[i].getCodigo(), modelos[i].getNombre(), modelos[i].getTipo(),
                tallas[i], colores[i], cantidades[i]});
            total += cantidades[i];
        }
        r.agregarFila(new Object[]{"TOTAL", "", "", "", "", total});
        r.setResumen("Total de prendas: " + total + "  |  combinaciones modelo-talla-color: " + n);
        return r;
    }

    private int acumular(ModeloPrenda[] modelos, Talla[] tallas, String[] colores, int[] cantidades, int n,
            ModeloPrenda m, Talla t, String color, int cantidad) {
        for (int i = 0; i < n; i++) {
            if (modelos[i].getCodigo().equals(m.getCodigo()) && tallas[i] == t && colores[i].equalsIgnoreCase(color)) {
                cantidades[i] += cantidad;
                return n;
            }
        }
        if (n == modelos.length) {
            return n; // límite del arreglo alcanzado
        }
        modelos[n] = m;
        tallas[n] = t;
        colores[n] = color;
        cantidades[n] = cantidad;
        return n + 1;
    }

    // =========================================================== 2. Consumo, merma y defectuosos

    public TablaReporte reporteConsumoTela(LocalDate desde, LocalDate hasta) {
        Pedido[] pedidos = sistema().getPedidos().listar();
        TablaReporte r = new TablaReporte(new String[]{"Pedido", "Cliente", "Estado", "Prendas",
            "Tela consumida (m)", "Merma (m)", "% Merma", "Defectuosas"}, pedidos.length + 1);
        double totalTela = 0;
        double totalMerma = 0;
        int totalDef = 0;
        int totalPrendas = 0;
        for (int i = 0; i < pedidos.length; i++) {
            Pedido p = pedidos[i];
            if (p.getMetrosConsumidos() <= 0 || !Fechas.enRango(p.getFechaRegistro(), desde, hasta)) {
                continue; // solo pedidos que ya pasaron por corte
            }
            double pct = p.getMetrosConsumidos() == 0 ? 0 : p.getMetrosMerma() * 100 / p.getMetrosConsumidos();
            r.agregarFila(new Object[]{p.getNumeroTexto(), p.getCliente().getNombre(), p.getEstado().toString(),
                p.getTotalPrendas(), metros(p.getMetrosConsumidos()), metros(p.getMetrosMerma()),
                String.format("%.1f%%", pct), p.getDefectuososTotales()});
            totalTela += p.getMetrosConsumidos();
            totalMerma += p.getMetrosMerma();
            totalDef += p.getDefectuososTotales();
            totalPrendas += p.getTotalPrendas();
        }
        r.agregarFila(new Object[]{"TOTAL", "", "", totalPrendas, metros(totalTela), metros(totalMerma),
            totalTela == 0 ? "" : String.format("%.1f%%", totalMerma * 100 / totalTela), totalDef});
        double tasaDef = totalPrendas == 0 ? 0 : totalDef * 100.0 / totalPrendas;
        r.setResumen(String.format("Tela consumida: %.2f m  |  Merma: %.2f m  |  Defectuosas: %d (%.1f%% de las prendas)",
                totalTela, totalMerma, totalDef, tasaDef));
        return r;
    }

    public TablaReporte reporteStockMinimo() {
        Tela[] telas = sistema().getInventario().telasBajoMinimo();
        Insumo[] insumos = sistema().getInventario().insumosBajoMinimo();
        TablaReporte r = new TablaReporte(new String[]{"Tipo", "Código", "Descripción", "Stock", "Stock mínimo",
            "Faltante", "Unidad"}, telas.length + insumos.length);
        for (int i = 0; i < telas.length; i++) {
            Tela t = telas[i];
            r.agregarFila(new Object[]{"Tela", t.getCodigo(), t.getDescripcion(), metros(t.getMetrosStock()),
                metros(t.getStockMinimo()), metros(t.getStockMinimo() - t.getMetrosStock()), "m"});
        }
        for (int i = 0; i < insumos.length; i++) {
            Insumo s = insumos[i];
            r.agregarFila(new Object[]{"Insumo", s.getCodigo(), s.getNombre(), s.getStock(), s.getStockMinimo(),
                s.getStockMinimo() - s.getStock(), s.getUnidad()});
        }
        r.setResumen(telas.length + " telas y " + insumos.length + " insumos por debajo del stock mínimo");
        return r;
    }

    // =========================================================== 3. Productividad

    public TablaReporte reporteVentasPorEjecutivo(LocalDate desde, LocalDate hasta) {
        Empleado[] empleados = sistema().getEmpleados().listar();
        Pedido[] pedidos = sistema().getPedidos().listar();
        TablaReporte r = new TablaReporte(new String[]{"Ejecutivo de Ventas", "Pedidos vendidos", "Prendas",
            "Monto vendido (S/)", "Cancelados"}, empleados.length + 1);
        int totPed = 0;
        int totPrendas = 0;
        double totMonto = 0;
        for (int i = 0; i < empleados.length; i++) {
            if (!(empleados[i] instanceof EjecutivoVentas)) {
                continue;
            }
            int vendidos = 0;
            int prendas = 0;
            int cancelados = 0;
            double monto = 0;
            for (int j = 0; j < pedidos.length; j++) {
                Pedido p = pedidos[j];
                if (p.getEjecutivo() != empleados[i] || !Fechas.enRango(p.getFechaRegistro(), desde, hasta)) {
                    continue;
                }
                if (p.getEstado() == EstadoPedido.CANCELADO) {
                    cancelados++;
                } else {
                    vendidos++;
                    prendas += p.getTotalPrendas();
                    monto += p.calcularTotal();
                }
            }
            r.agregarFila(new Object[]{empleados[i].getNombreCompleto(), vendidos, prendas, dinero(monto), cancelados});
            totPed += vendidos;
            totPrendas += prendas;
            totMonto += monto;
        }
        r.agregarFila(new Object[]{"TOTAL", totPed, totPrendas, dinero(totMonto), ""});
        r.setResumen("Pedidos vendidos: " + totPed + "  |  Monto total: S/ " + dinero(totMonto));
        return r;
    }

    public TablaReporte reporteEntregasPorJefe(LocalDate desde, LocalDate hasta) {
        Empleado[] empleados = sistema().getEmpleados().listar();
        Pedido[] pedidos = sistema().getPedidos().listar();
        TablaReporte r = new TablaReporte(new String[]{"Jefe de Producción", "Pedidos a cargo", "Entregados",
            "Entregados a tiempo", "% a tiempo"}, empleados.length + 1);
        int totCargo = 0;
        int totEnt = 0;
        int totTiempo = 0;
        for (int i = 0; i < empleados.length; i++) {
            if (!(empleados[i] instanceof JefeProduccion)) {
                continue;
            }
            int cargo = 0;
            int entregados = 0;
            int aTiempo = 0;
            for (int j = 0; j < pedidos.length; j++) {
                Pedido p = pedidos[j];
                if (p.getJefeProduccion() != empleados[i]) {
                    continue;
                }
                cargo++;
                if (p.getEstado() == EstadoPedido.ENTREGADO && Fechas.enRango(p.getFechaEntregaReal(), desde, hasta)) {
                    entregados++;
                    if (p.entregadoATiempo()) {
                        aTiempo++;
                    }
                }
            }
            r.agregarFila(new Object[]{empleados[i].getNombreCompleto(), cargo, entregados, aTiempo,
                entregados == 0 ? "-" : String.format("%.0f%%", aTiempo * 100.0 / entregados)});
            totCargo += cargo;
            totEnt += entregados;
            totTiempo += aTiempo;
        }
        r.agregarFila(new Object[]{"TOTAL", totCargo, totEnt, totTiempo,
            totEnt == 0 ? "-" : String.format("%.0f%%", totTiempo * 100.0 / totEnt)});
        r.setResumen("Entregados en el rango: " + totEnt + "  |  a tiempo: " + totTiempo);
        return r;
    }

    // =========================================================== 4. Ingresos y margen

    /** Ingresos (sin IGV) y margen de los pedidos entregados en el rango, por concepto. */
    public TablaReporte reporteIngresosMargen(LocalDate desde, LocalDate hasta) {
        String[] conceptos = {"Polo", "Jean", "Casaca", "(-) Descuentos a clientes", "Servicios de acabado",
            "Paquetes promocionales"};
        double[] ingresos = new double[conceptos.length];
        double[] costos = new double[conceptos.length];
        int entregados = 0;

        Pedido[] pedidos = sistema().getPedidos().listar();
        for (int i = 0; i < pedidos.length; i++) {
            Pedido p = pedidos[i];
            if (p.getEstado() != EstadoPedido.ENTREGADO || !Fechas.enRango(p.getFechaEntregaReal(), desde, hasta)) {
                continue;
            }
            entregados++;
            for (int j = 0; j < p.getCantidadDetalles(); j++) {
                DetallePedido d = p.getDetalle(j);
                int idx = indiceConcepto(conceptos, d.getModelo().getTipo());
                ingresos[idx] += d.getSubtotal();
                costos[idx] += d.getCostoTotal();
            }
            ingresos[3] -= p.calcularDescuento();
            ingresos[4] += p.calcularSubtotalServicios();
            costos[4] += p.getCostoServicios();
            ingresos[5] += p.calcularSubtotalPaquetes();
            costos[5] += p.getCostoPaquetes();
        }
        TablaReporte r = new TablaReporte(new String[]{"Concepto", "Ingreso sin IGV (S/)", "Costo producción (S/)",
            "Margen (S/)", "% Margen"}, conceptos.length + 1);
        double totIng = 0;
        double totCos = 0;
        for (int i = 0; i < conceptos.length; i++) {
            double margen = ingresos[i] - costos[i];
            r.agregarFila(new Object[]{conceptos[i], dinero(ingresos[i]), dinero(costos[i]), dinero(margen),
                ingresos[i] > 0 ? String.format("%.1f%%", margen * 100 / ingresos[i]) : "-"});
            totIng += ingresos[i];
            totCos += costos[i];
        }
        r.agregarFila(new Object[]{"TOTAL", dinero(totIng), dinero(totCos), dinero(totIng - totCos),
            totIng > 0 ? String.format("%.1f%%", (totIng - totCos) * 100 / totIng) : "-"});
        r.setResumen(String.format("Pedidos entregados: %d  |  Ingresos: S/ %,.2f  |  Margen: S/ %,.2f",
                entregados, totIng, totIng - totCos));
        return r;
    }

    private int indiceConcepto(String[] conceptos, String tipo) {
        for (int i = 0; i < conceptos.length; i++) {
            if (conceptos[i].equals(tipo)) {
                return i;
            }
        }
        return 0;
    }
}
