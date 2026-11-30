package textil;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import textil.gestor.DatosPrueba;
import textil.vista.LoginFrame;

/**
 * Punto de entrada del Sistema de Gestión de Producción - Empresa Textil Gamarra.
 * Curso: Programación Orientada a Objetos 2026-2.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Main {

    public static void main(String[] args) {
        configurarAspecto();
        DatosPrueba.cargar(); // datos en memoria (arreglos de objetos)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /** Aspecto Nimbus y botones de los cuadros de diálogo en español. */
    public static void configurarAspecto() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // si Nimbus no está disponible se usa el aspecto por defecto
        }
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
    }
}
