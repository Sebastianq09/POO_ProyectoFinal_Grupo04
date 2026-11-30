package textil.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilidades para manejar fechas en formato dd/MM/yyyy.
 *
 * @author César Sebastian Porras Urbina (Grupo 04)
 */
public final class Fechas {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Fechas() {
    }

    /** Convierte un texto dd/MM/yyyy en fecha. Devuelve null si el formato es incorrecto. */
    public static LocalDate parsear(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FORMATO);
    }

    public static String formatear(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_HORA);
    }

    /** Días hábiles (lunes a viernes) desde el día siguiente a 'desde' hasta 'hasta' inclusive. */
    public static int diasHabiles(LocalDate desde, LocalDate hasta) {
        int dias = 0;
        LocalDate d = desde.plusDays(1);
        while (!d.isAfter(hasta)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) {
                dias++;
            }
            d = d.plusDays(1);
        }
        return dias;
    }

    /** true si la fecha está dentro del rango [desde, hasta]. */
    public static boolean enRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }
}
