package textil.util;

/**
 * Validaciones de formato reutilizadas por las clases del modelo.
 *
 * @author Sebastian Alejandro Quispe Colque (Grupo 04)
 */
public final class Validador {

    private Validador() {
    }

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean soloDigitos(String s, int longitud) {
        if (s == null || s.length() != longitud) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean esDni(String s) {
        return soloDigitos(s, 8);
    }

    public static boolean esRuc(String s) {
        return soloDigitos(s, 11) && (s.startsWith("10") || s.startsWith("15")
                || s.startsWith("17") || s.startsWith("20"));
    }

    public static boolean esCorreo(String s) {
        if (vacio(s)) {
            return false;
        }
        int arroba = s.indexOf('@');
        return arroba > 0 && s.indexOf('.', arroba) > arroba + 1 && !s.endsWith(".");
    }

    public static String formatoMoneda(double monto) {
        return String.format("S/ %,.2f", monto);
    }

    public static String formatoNumero(double n) {
        return String.format("%,.2f", n);
    }
}
