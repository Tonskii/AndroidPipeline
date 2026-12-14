package si.um.feri.easyreader.utils;

/**
 * Preverjanje črtnih kod EAN-8 in EAN-13 (dolžina + kontrolna števka).
 * Razred je Android-neodvisen in ga testiramo z JVM unit testi.
 */
public final class BarcodeUtils {

    public static final String TYPE_EAN_8 = "EAN-8";
    public static final String TYPE_EAN_13 = "EAN-13";

    /** Rezultat preverjanja kode. */
    public enum Result {
        OK,
        EMPTY,
        NOT_DIGITS,
        BAD_LENGTH,
        BAD_CHECKSUM
    }

    private BarcodeUtils() {
    }

    /** Odstrani presledke in vezaje, ki jih uporabnik pogosto vnese pri prepisovanju kode. */
    public static String normalize(CharSequence raw) {
        if (raw == null) {
            return "";
        }
        return raw.toString().replaceAll("[\\s-]", "");
    }

    public static Result validate(CharSequence raw) {
        String code = normalize(raw);
        if (code.isEmpty()) {
            return Result.EMPTY;
        }
        if (!code.matches("\\d+")) {
            return Result.NOT_DIGITS;
        }
        if (code.length() != 8 && code.length() != 13) {
            return Result.BAD_LENGTH;
        }
        int expected = checkDigit(code.substring(0, code.length() - 1));
        int actual = code.charAt(code.length() - 1) - '0';
        return expected == actual ? Result.OK : Result.BAD_CHECKSUM;
    }

    public static boolean isValid(CharSequence raw) {
        return validate(raw) == Result.OK;
    }

    /** Vrne "EAN-8" ali "EAN-13" za veljavno kodo, sicer null. */
    public static String typeOf(CharSequence raw) {
        if (!isValid(raw)) {
            return null;
        }
        return normalize(raw).length() == 8 ? TYPE_EAN_8 : TYPE_EAN_13;
    }

    /**
     * Izračuna kontrolno števko EAN za podano kodo brez zadnje števke.
     * Števke se od desne proti levi izmenično utežijo s 3 in 1.
     */
    public static int checkDigit(String payload) {
        int sum = 0;
        for (int i = 0; i < payload.length(); i++) {
            int digit = payload.charAt(payload.length() - 1 - i) - '0';
            sum += (i % 2 == 0) ? digit * 3 : digit;
        }
        return (10 - (sum % 10)) % 10;
    }
}
