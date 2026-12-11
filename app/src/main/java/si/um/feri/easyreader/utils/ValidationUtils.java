package si.um.feri.easyreader.utils;

import java.util.regex.Pattern;

/**
 * Čiste (Android-neodvisne) metode za preverjanje vnosov, da jih lahko testiramo
 * tudi z navadnimi JUnit testi na JVM.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtils() {
    }

    /** Vrne true, če je niz null ali vsebuje samo presledke. */
    public static boolean isBlank(CharSequence value) {
        return value == null || value.toString().trim().isEmpty();
    }

    /** Vrne obrezan niz ali prazen niz, če je vrednost null. */
    public static String trimmed(CharSequence value) {
        return value == null ? Constants.STRING_EMPTY : value.toString().trim();
    }

    public static boolean isValidEmail(CharSequence email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.toString().trim()).matches();
    }
}
