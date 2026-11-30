package textil.gestor;

import java.time.LocalDate;
import textil.modelo.*;

/**
 * Carga datos de prueba en memoria al iniciar la aplicación, para poder
 * demostrar todas las funcionalidades sin tener que ingresar todo a mano.
 *
 * @author Williams Isaac Oroya Torres (Grupo 04)
 */
public final class DatosPrueba {

    private DatosPrueba() {
    }

    public static void cargar() {
        Sistema s = Sistema.getInstancia();
        LocalDate hoy = LocalDate.now();

        // ------------------------------------------------ Empleados (RF01)
        GestorEmpleados ge = s.getEmpleados();
        Administrador admin = new Administrador("70123456", "Carlos", "Mendoza Ríos", "admin", "admin123");
        EjecutivoVentas ana = new EjecutivoVentas("70234567", "Ana", "Torres Salazar", "ventas", "ventas123");
        EjecutivoVentas luis = new EjecutivoVentas("70345678", "Luis", "Paredes Gómez", "lparedes", "ventas456");
        JefeProduccion jorge = new JefeProduccion("70456789", "Jorge", "Huamán Ccori", "produccion", "prod123");
        JefeProduccion maria = new JefeProduccion("70567890", "María", "Flores Cárdenas", "mflores", "prod456");
        ge.registrar(admin);
        ge.registrar(ana);
        ge.registrar(luis);
        ge.registrar(jorge);
        ge.registrar(maria);

        // ------------------------------------------------ Telas e insumos (RF04)
        GestorInventario gi = s.getInventario();
        Tela pimaNegro = new Tela("T001", "Jersey Algodón Pima", "negro", 900, 14.50, 150);
        Tela pimaBlanco = new Tela("T002", "Jersey Algodón Pima", "blanco", 700, 14.50, 150);
        Tela pimaAzul = new Tela("T003", "Jersey Algodón Pima", "azul marino", 260, 14.50, 100);
        Tela pimaRojo = new Tela("T004", "Jersey Algodón Pima", "rojo", 60, 14.50, 100);
        Tela denimAzul = new Tela("T005", "Denim 14oz", "azul", 900, 18.00, 200);
        Tela denimNegro = new Tela("T006", "Denim 14oz", "negro", 250, 18.50, 100);
        Tela taslanNegro = new Tela("T007", "Taslan Impermeable", "negro", 500, 12.00, 120);
        Tela taslanAzul = new Tela("T008", "Taslan Impermeable", "azul marino", 350, 12.00, 120);
        gi.registrarTela(pimaNegro);
        gi.registrarTela(pimaBlanco);
        gi.registrarTela(pimaAzul);
        gi.registrarTela(pimaRojo);
        gi.registrarTela(denimAzul);
        gi.registrarTela(denimNegro);
        gi.registrarTela(taslanNegro);
        gi.registrarTela(taslanAzul);

        Insumo etiqueta = new Insumo("I001", "Etiqueta de marca", "unid", 6000, 1000, 0.15);
        Insumo boton = new Insumo("I002", "Botón metálico para jean", "unid", 1200, 300, 0.40);
        Insumo remache = new Insumo("I003", "Remache de cobre", "unid", 3000, 800, 0.10);
        Insumo cierreCorto = new Insumo("I004", "Cierre metálico 18 cm", "unid", 600, 150, 0.80);
        Insumo cierreLargo = new Insumo("I005", "Cierre de nylon 60 cm", "unid", 500, 150, 1.50);
        Insumo broche = new Insumo("I006", "Broche de presión", "unid", 1500, 400, 0.25);
        Insumo hilo = new Insumo("I007", "Hilo poliéster 40/2", "conos", 80, 100, 6.50);
        gi.registrarInsumo(etiqueta);
        gi.registrarInsumo(boton);
        gi.registrarInsumo(remache);
        gi.registrarInsumo(cierreCorto);
        gi.registrarInsumo(cierreLargo);
        gi.registrarInsumo(broche);
        gi.registrarInsumo(hilo);

        // ------------------------------------------------ Modelos (RF02)
        GestorModelos gm = s.getModelos();
        Polo poloPima = new Polo("POL-001", "Polo Clásico Pima", pimaNegro,
                new double[]{0.45, 0.50, 0.56, 0.62}, 12, 29.90, 3.50, true);
        poloPima.agregarInsumo(etiqueta, 1);
        Polo poloEscolar = new Polo("POL-002", "Polo Escolar Deportivo", pimaBlanco,
                new double[]{0.42, 0.47, 0.53, 0.59}, 10, 22.00, 3.00, true);
        poloEscolar.agregarInsumo(etiqueta, 1);
        Jean jeanClasico = new Jean("JEA-001", "Jean Clásico Hombre", denimAzul,
                new double[]{1.10, 1.20, 1.30, 1.42}, 35, 89.90, 9.00, true, 5.50);
        jeanClasico.agregarInsumo(boton, 1);
        jeanClasico.agregarInsumo(remache, 6);
        jeanClasico.agregarInsumo(cierreCorto, 1);
        Jean jeanSlim = new Jean("JEA-002", "Jean Slim Dama", denimAzul,
                new double[]{1.00, 1.10, 1.20, 1.30}, 32, 84.90, 8.50, true, 6.00);
        jeanSlim.agregarInsumo(boton, 1);
        jeanSlim.agregarInsumo(remache, 4);
        jeanSlim.agregarInsumo(cierreCorto, 1);
        Casaca casacaCorp = new Casaca("CAS-001", "Casaca Corporativa Taslan", taslanNegro,
                new double[]{1.40, 1.50, 1.62, 1.75}, 45, 129.90, 12.00, true, 10.00, 7.00);
        casacaCorp.agregarInsumo(cierreLargo, 1);
        casacaCorp.agregarInsumo(broche, 4);
        casacaCorp.agregarInsumo(etiqueta, 1);
        Casaca rompevientos = new Casaca("CAS-002", "Casaca Rompevientos Promocional", taslanAzul,
                new double[]{1.20, 1.30, 1.40, 1.50}, 30, 69.90, 8.00, false, 0.00, 4.00);
        rompevientos.agregarInsumo(cierreLargo, 1);
        gm.registrar(poloPima);
        gm.registrar(poloEscolar);
        gm.registrar(jeanClasico);
        gm.registrar(jeanSlim);
        gm.registrar(casacaCorp);
        gm.registrar(rompevientos);

        // ------------------------------------------------ Servicios y paquetes (RF04)
        GestorServicios gs = s.getServicios();
        ServicioAcabado estampado = new ServicioAcabado("SER-01", "Estampado serigráfico", 3.50, 1.60, true, true);
        ServicioAcabado bordado = new ServicioAcabado("SER-02", "Bordado de logo", 5.00, 2.20, true, true);
        ServicioAcabado empaque = new ServicioAcabado("SER-03", "Empaque personalizado", 1.20, 0.50, false, false);
        gs.registrarServicio(estampado);
        gs.registrarServicio(bordado);
        gs.registrarServicio(empaque);

        PaquetePromocional uniforme = new PaquetePromocional("PAQ-01", "Uniforme Escolar Completo", 159.00);
        uniforme.agregarPrenda(poloEscolar, 2);
        uniforme.agregarPrenda(casacaCorp, 1);
        uniforme.agregarServicio(bordado);
        PaquetePromocional kit = new PaquetePromocional("PAQ-02", "Kit Corporativo", 175.00);
        kit.agregarPrenda(poloPima, 2);
        kit.agregarPrenda(casacaCorp, 1);
        kit.agregarServicio(bordado);
        gs.registrarPaquete(uniforme);
        gs.registrarPaquete(kit);

        // ------------------------------------------------ Clientes (RF03)
        GestorClientes gc = s.getClientes();
        Cliente rosa = new ClienteMinorista("45678912", "Rosa Quispe Mamani", "987654321",
                "rosa.quispe@gmail.com", "Av. Aviación 1450, La Victoria");
        Cliente norte = new ClienteMayorista("20512345678", "Distribuidora Textil del Norte S.A.C.", "944556677",
                "compras@textilnorte.pe", "Av. España 345, Trujillo");
        Cliente colegio = new ClienteInstitucional("20456789123", "I.E.P. San Agustín", "955667788",
                "administracion@sanagustin.edu.pe", "Av. Javier Prado Este 980, San Isidro");
        Cliente minera = new ClienteInstitucional("20345678901", "Corporación Minera del Sur S.A.", "966778899",
                "logistica@minerasur.com.pe", "Calle Los Pinos 220, Arequipa");
        Cliente huaman = new ClienteMayorista("10456789121", "Inversiones Huamán", "977889900",
                "ventas@invhuaman.pe", "Jr. Antonio Bazo 780, La Victoria");
        gc.registrar(rosa);
        gc.registrar(norte);
        gc.registrar(colegio);
        gc.registrar(minera);
        gc.registrar(huaman);

        // ------------------------------------------------ Pedidos en distintos estados (RF05, RF06, RF07)
        GestorPedidos gp = s.getPedidos();

        // 1. Entregado a tiempo, con defectuosos reconfeccionados y factura
        Pedido p1 = nuevo(gp, norte, ana, hoy.minusDays(25), hoy.minusDays(8));
        p1.agregarDetalle(new DetallePedido(poloPima, "negro", Talla.S, 60));
        p1.agregarDetalle(new DetallePedido(poloPima, "negro", Talla.M, 100));
        p1.agregarDetalle(new DetallePedido(poloPima, "negro", Talla.L, 90));
        p1.agregarDetalle(new DetallePedido(poloPima, "negro", Talla.XL, 50));
        p1.agregarServicio(new DetalleServicio(empaque));
        registrar(gp, p1);
        gp.confirmar(p1, p1.getMontoAdelantoRequerido(), ana);
        gp.iniciarCorte(p1, jorge);
        gp.iniciarConfeccion(p1, jorge);
        gp.terminarConfeccion(p1, jorge);
        gp.registrarControlCalidad(p1, new int[]{0, 4, 2, 0}, jorge);
        gp.reconfeccionarDefectuosos(p1, jorge);
        gp.registrarControlCalidad(p1, new int[]{0, 0, 0, 0}, jorge);
        gp.despachar(p1, new Factura(p1, norte.getDocumento(), norte.getNombre()), ana);
        p1.setFechaEntregaReal(hoy.minusDays(9));
        p1.getComprobante().setFecha(hoy.minusDays(9));

        // 2. Uniformes escolares en confección
        Pedido p2 = nuevo(gp, colegio, luis, hoy.minusDays(12), hoy.plusDays(6));
        p2.agregarPaquete(new DetallePaquete(uniforme, Talla.M, "azul marino", 50));
        p2.agregarPaquete(new DetallePaquete(uniforme, Talla.L, "azul marino", 30));
        registrar(gp, p2);
        gp.confirmar(p2, p2.getMontoAdelantoRequerido(), luis);
        gp.iniciarCorte(p2, maria);
        gp.iniciarConfeccion(p2, maria);

        // 3. Casacas corporativas con bordado, confirmadas
        Pedido p3 = nuevo(gp, minera, ana, hoy.minusDays(5), hoy.plusDays(14));
        p3.agregarDetalle(new DetallePedido(casacaCorp, "negro", Talla.M, 40));
        p3.agregarDetalle(new DetallePedido(casacaCorp, "negro", Talla.L, 30));
        p3.agregarDetalle(new DetallePedido(casacaCorp, "negro", Talla.XL, 10));
        p3.agregarServicio(new DetalleServicio(bordado));
        registrar(gp, p3);
        gp.confirmar(p3, p3.getMontoAdelantoRequerido(), ana);

        // 4. Jeans de cliente minorista, recién registrado (pendiente de adelanto)
        Pedido p4 = nuevo(gp, rosa, ana, hoy.minusDays(1), hoy.plusDays(12));
        p4.agregarDetalle(new DetallePedido(jeanClasico, "azul", Talla.S, 15));
        p4.agregarDetalle(new DetallePedido(jeanClasico, "azul", Talla.M, 25));
        p4.agregarDetalle(new DetallePedido(jeanClasico, "azul", Talla.L, 20));
        registrar(gp, p4);

        // 5. Jeans en control de calidad con defectuosos pendientes
        Pedido p5 = nuevo(gp, huaman, luis, hoy.minusDays(15), hoy.plusDays(3));
        p5.agregarDetalle(new DetallePedido(jeanSlim, "negro", Talla.S, 30));
        p5.agregarDetalle(new DetallePedido(jeanSlim, "negro", Talla.M, 40));
        p5.agregarDetalle(new DetallePedido(jeanSlim, "negro", Talla.L, 30));
        registrar(gp, p5);
        gp.confirmar(p5, p5.getMontoAdelantoRequerido(), luis);
        gp.iniciarCorte(p5, jorge);
        gp.iniciarConfeccion(p5, jorge);
        gp.terminarConfeccion(p5, jorge);
        gp.registrarControlCalidad(p5, new int[]{2, 0, 3, 0}, jorge);

        // 6. Cancelado antes del corte (adelanto devuelto)
        Pedido p6 = nuevo(gp, rosa, luis, hoy.minusDays(20), hoy.minusDays(5));
        p6.agregarDetalle(new DetallePedido(poloPima, "blanco", Talla.M, 50));
        registrar(gp, p6);
        gp.confirmar(p6, p6.getMontoAdelantoRequerido(), luis);
        gp.cancelar(p6, luis, "El cliente cambió de proveedor");

        // 7. Kits corporativos listos para despacho
        Pedido p7 = nuevo(gp, minera, ana, hoy.minusDays(18), hoy.plusDays(1));
        p7.agregarPaquete(new DetallePaquete(kit, Talla.M, "negro", 20));
        p7.agregarPaquete(new DetallePaquete(kit, Talla.L, "negro", 15));
        registrar(gp, p7);
        gp.confirmar(p7, p7.getMontoAdelantoRequerido(), ana);
        gp.iniciarCorte(p7, jorge);
        gp.iniciarConfeccion(p7, jorge);
        gp.terminarConfeccion(p7, jorge);
        gp.terminarAcabado(p7, jorge);
        gp.registrarControlCalidad(p7, new int[]{0, 0, 0, 0}, jorge);

        // 8. Polos escolares estampados, entregados con retraso
        Pedido p8 = nuevo(gp, colegio, luis, hoy.minusDays(30), hoy.minusDays(12));
        p8.agregarDetalle(new DetallePedido(poloEscolar, "blanco", Talla.S, 40));
        p8.agregarDetalle(new DetallePedido(poloEscolar, "blanco", Talla.M, 80));
        p8.agregarServicio(new DetalleServicio(estampado));
        registrar(gp, p8);
        gp.confirmar(p8, p8.getMontoAdelantoRequerido(), luis);
        gp.iniciarCorte(p8, maria);
        gp.iniciarConfeccion(p8, maria);
        gp.terminarConfeccion(p8, maria);
        gp.terminarAcabado(p8, maria);
        gp.registrarControlCalidad(p8, new int[]{0, 0, 0, 0}, maria);
        gp.despachar(p8, new Factura(p8, colegio.getDocumento(), colegio.getNombre()), luis);
        p8.setFechaEntregaReal(hoy.minusDays(10));
        p8.getComprobante().setFecha(hoy.minusDays(10));
    }

    private static Pedido nuevo(GestorPedidos gp, Cliente c, EjecutivoVentas e, LocalDate registro, LocalDate entrega) {
        Pedido p = new Pedido(c, e, entrega);
        p.setFechaRegistro(registro);
        return p;
    }

    /** Los pedidos históricos se guardan sin validar la fecha (ya están en el pasado). */
    private static void registrar(GestorPedidos gp, Pedido p) {
        gp.guardar(p);
        p.cambiarEstado(EstadoPedido.REGISTRADO, p.getEjecutivo().getNombreCompleto(), "Pedido registrado");
    }
}
