package si.um.feri.easyreader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import si.um.feri.easyreader.utils.ValidationUtils;

/**
 * Hitri JVM testi za logiko preverjanja vnosov (brez emulatorja).
 */
public class ValidationUtilsTest {

    @Test
    public void isBlank_prepozna_prazne_vnose() {
        assertTrue(ValidationUtils.isBlank(null));
        assertTrue(ValidationUtils.isBlank(""));
        assertTrue(ValidationUtils.isBlank("   \t "));
        assertFalse(ValidationUtils.isBlank(" a "));
    }

    @Test
    public void trimmed_odstrani_presledke_in_obvlada_null() {
        assertEquals("", ValidationUtils.trimmed(null));
        assertEquals("janez", ValidationUtils.trimmed("  janez  "));
    }

    @Test
    public void isValidEmail_sprejme_veljavne_naslove() {
        assertTrue(ValidationUtils.isValidEmail("janez.novak@student.um.si"));
        assertTrue(ValidationUtils.isValidEmail("  a+b@feri.si "));
    }

    @Test
    public void isValidEmail_zavrne_neveljavne_naslove() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("ni-email"));
        assertFalse(ValidationUtils.isValidEmail("janez@"));
        assertFalse(ValidationUtils.isValidEmail("@um.si"));
        assertFalse(ValidationUtils.isValidEmail("janez@um"));
        assertFalse(ValidationUtils.isValidEmail("janez novak@um.si"));
    }

    @Test
    public void isStrongPassword_zahteva_dolzino_crko_in_stevilko() {
        assertTrue(ValidationUtils.isStrongPassword("Geslo1"));
        assertTrue(ValidationUtils.isStrongPassword("Skrivnost123!"));
        assertFalse(ValidationUtils.isStrongPassword(null));
        assertFalse(ValidationUtils.isStrongPassword("Ges1"));        // prekratko
        assertFalse(ValidationUtils.isStrongPassword("samocrke"));    // brez številke
        assertFalse(ValidationUtils.isStrongPassword("12345678"));    // brez črke
        assertFalse(ValidationUtils.isStrongPassword("Geslo 123"));   // presledek
    }
}
