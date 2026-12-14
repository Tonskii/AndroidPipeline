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

    /** Najmanjša dovoljena dolžina gesla. */
    public static final int MIN_PASSWORD_LENGTH = 6;

    /**
     * Močno geslo: vsaj {@link #MIN_PASSWORD_LENGTH} znakov, vsaj ena črka in vsaj ena številka,
     * brez presledkov.
     */
    public static boolean isStrongPassword(CharSequence password) {
        if (password == null) {
            return false;
        }
        String p = password.toString();
        if (p.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (Character.isWhitespace(c)) {
                return false;
            }
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }
}
