package textil;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import textil.gestor.DatosPrueba;
import textil.vista.LoginFrame;

/**
 * Punto de entrada del Sistema de Gestión de Producción - Empresa Textil Gamarra.
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public class Main {
    public static void main(String[] args) {
        configurarAspecto();
        DatosPrueba.cargar();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    public static void configurarAspecto() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
    }
}
