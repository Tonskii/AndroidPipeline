package si.um.feri.easyreader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import si.um.feri.easyreader.utils.BarcodeUtils;
import si.um.feri.easyreader.utils.BarcodeUtils.Result;

/**
 * JVM testi za preverjanje črtnih kod EAN-8 / EAN-13.
 */
public class BarcodeUtilsTest {

    @Test
    public void kontrolnaStevka_izracunana_po_standardu_EAN() {
        assertEquals(1, BarcodeUtils.checkDigit("400638133393"));   // 4006381333931
        assertEquals(7, BarcodeUtils.checkDigit("590123412345"));   // 5901234123457
        assertEquals(4, BarcodeUtils.checkDigit("9638507"));        // 96385074
        assertEquals(0, BarcodeUtils.checkDigit("000000000000"));
    }

    @Test
    public void veljavne_kode_in_vrsta_kode() {
        assertEquals(Result.OK, BarcodeUtils.validate("4006381333931"));
        assertEquals(BarcodeUtils.TYPE_EAN_13, BarcodeUtils.typeOf("4006381333931"));
        assertEquals(Result.OK, BarcodeUtils.validate("96385074"));
        assertEquals(BarcodeUtils.TYPE_EAN_8, BarcodeUtils.typeOf("96385074"));
    }

    @Test
    public void presledki_in_vezaji_se_ignorirajo() {
        assertEquals("4006381333931", BarcodeUtils.normalize(" 4 006381-333931 "));
        assertTrue(BarcodeUtils.isValid("4006-3813-33931"));
        assertEquals("", BarcodeUtils.normalize(null));
    }

    @Test
    public void neveljavne_kode_vrnejo_pravi_razlog() {
        assertEquals(Result.EMPTY, BarcodeUtils.validate(null));
        assertEquals(Result.EMPTY, BarcodeUtils.validate("  - "));
        assertEquals(Result.NOT_DIGITS, BarcodeUtils.validate("40063813339A1"));
        assertEquals(Result.BAD_LENGTH, BarcodeUtils.validate("123456789"));
        assertEquals(Result.BAD_LENGTH, BarcodeUtils.validate("12345678901234"));
        assertEquals(Result.BAD_CHECKSUM, BarcodeUtils.validate("4006381333932"));
        assertEquals(Result.BAD_CHECKSUM, BarcodeUtils.validate("96385075"));
        assertFalse(BarcodeUtils.isValid("4006381333932"));
        assertNull(BarcodeUtils.typeOf("4006381333932"));
    }
}
