package textil.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import textil.modelo.Empleado;
import textil.modelo.Opcion;

/**
 * Menú principal. Las opciones se construyen a partir de getOpciones() del
 * empleado conectado (polimorfismo): cada rol ve solo lo que le corresponde (RF09).
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class MenuPrincipalFrame extends VentanaBase {

    private final Empleado usuario;

    public MenuPrincipalFrame() {
        super("Menú principal", 520, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        usuario = sistema.getUsuarioActual();

        JPanel cabecera = new JPanel(new GridLayout(2, 1));
        cabecera.add(titulo("Bienvenido(a), " + usuario.getNombreCompleto()));
        cabecera.add(new JLabel("Rol: " + usuario.getRol() + "   |   Usuario: " + usuario.getUsuario()));
        add(cabecera, BorderLayout.NORTH);

        String[] opciones = usuario.getOpciones();
        JPanel panelBotones = new JPanel(new GridLayout(opciones.length, 1, 6, 6));
        panelBotones.setBorder(BorderFactory.createTitledBorder("Opciones disponibles"));

        JMenuBar barra = new JMenuBar();
        JMenu menuOpciones = new JMenu("Opciones");
        JMenu menuSesion = new JMenu("Sesión");

        for (int i = 0; i < opciones.length; i++) {
            final String opcion = opciones[i];
            JButton b = boton(opcion);
            b.setPreferredSize(new Dimension(300, 40));
            b.addActionListener(e -> abrir(opcion));
            panelBotones.add(b);
            JMenuItem item = new JMenuItem(opcion);
            item.addActionListener(e -> abrir(opcion));
            menuOpciones.add(item);
        }
        JMenuItem cerrar = new JMenuItem("Cerrar sesión");
        cerrar.addActionListener(e -> cerrarSesion());
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> System.exit(0));
        menuSesion.add(cerrar);
        menuSesion.add(salir);
        barra.add(menuOpciones);
        barra.add(menuSesion);
        setJMenuBar(barra);

        add(panelBotones, BorderLayout.CENTER);
        JButton btnCerrar = boton("Cerrar sesión");
        btnCerrar.addActionListener(e -> cerrarSesion());
        add(btnCerrar, BorderLayout.SOUTH);
    }

    private void abrir(String opcion) {
        if (!usuario.tieneAcceso(opcion)) {
            error("Acceso denegado para el rol " + usuario.getRol() + ".");
            return;
        }
        JFrame ventana;
        switch (opcion) {
            case Opcion.EMPLEADOS:
                ventana = new EmpleadosFrame();
                break;
            case Opcion.MODELOS:
                ventana = new ModelosFrame();
                break;
            case Opcion.MATERIA_PRIMA:
                ventana = new MateriaPrimaFrame();
                break;
            case Opcion.SERVICIOS_PAQUETES:
                ventana = new ServiciosPaquetesFrame();
                break;
            case Opcion.CLIENTES:
                ventana = new ClientesFrame();
                break;
            case Opcion.NUEVO_PEDIDO:
                ventana = new NuevoPedidoFrame();
                break;
            case Opcion.PEDIDOS:
                ventana = new PedidosFrame();
                break;
            case Opcion.COMPROBANTES:
                ventana = new ComprobantesFrame();
                break;
            case Opcion.PRODUCCION:
                ventana = new ProduccionFrame();
                break;
            case Opcion.REPORTES:
                ventana = new ReportesFrame();
                break;
            case Opcion.TABLERO:
                ventana = new TableroFrame();
                break;
            case Opcion.STOCK_TELAS:
                ventana = new StockTelasFrame();
                break;
            default:
                return;
        }
        ventana.setVisible(true);
    }

    private void cerrarSesion() {
        if (!confirmar("¿Desea cerrar sesión?")) {
            return;
        }
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w != this) {
                w.dispose();
            }
        }
        sistema.cerrarSesion();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
