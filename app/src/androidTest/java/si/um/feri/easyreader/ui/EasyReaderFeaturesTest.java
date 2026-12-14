package si.um.feri.easyreader.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static si.um.feri.easyreader.ui.TestHelpers.atPosition;
import static si.um.feri.easyreader.ui.TestHelpers.dao;
import static si.um.feri.easyreader.ui.TestHelpers.hasInputError;
import static si.um.feri.easyreader.ui.TestHelpers.hasItemCount;
import static si.um.feri.easyreader.ui.TestHelpers.hasNoInputError;
import static si.um.feri.easyreader.ui.TestHelpers.str;
import static si.um.feri.easyreader.ui.TestHelpers.vnosDao;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import si.um.feri.easyreader.BuildConfig;
import si.um.feri.easyreader.R;
import si.um.feri.easyreader.activities.LoginActivity;
import si.um.feri.easyreader.activities.ManualInputActivity;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.database.model.tables.ERVnos;

/**
 * Funkcionalni UI testi za nove funkcionalnosti: ročni vnos kod, zgodovina vnosov in profil.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class EasyReaderFeaturesTest {

    private static final String EAN13 = "4006381333931";
    private static final String EAN13_B = "5901234123457";
    private static final String EAN8 = "96385074";
    private static final String EAN8_TUJ = "40170725";

    private ActivityScenario<?> scenario;

    @Before
    public void setUp() {
        TestHelpers.resetAppState();
        TestHelpers.seedUser("marija", "Marija Horvat", "Skrivnost1", "marija@um.si");
    }

    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
        TestHelpers.finishAllActivities();
        TestHelpers.resetAppState();
    }

    // ---------------------------------------------------------------------------------------------
    // TC4: Ročni vnos črtne kode (validacija EAN, količina, združevanje, omejitev)
    // ---------------------------------------------------------------------------------------------

    /**
     * Preveri vse razloge zavrnitve kode (prazna, nenumerična, napačna dolžina, napačna kontrolna
     * števka), sprotni prikaz vrste kode, meje izbirnika količine, shranjevanje v bazo,
     * združevanje ponovnega vnosa iste kode in zavrnitev, ko bi skupna količina presegla 999.
     */
    @Test
    public void tc4_rocniVnos_validacijaEanKolicinaInZdruzevanje() {
        TestHelpers.seedVnos("marija", EAN13_B, 990, "Paleta", 1000L);
        scenario = TestHelpers.launchMainFor("marija");

        // Info dialog prikaže verzijo aplikacije
        onView(withId(R.id.bInfo)).perform(click());
        onView(withId(android.R.id.message)).inRoot(isDialog())
                .check(matches(withText(str(R.string.str_text_info_vsebina, BuildConfig.VERSION_NAME))));
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

        onView(withId(R.id.bInput)).perform(click());

        // Začetno stanje obrazca
        onView(withId(R.id.tvTipKode)).check(matches(withText(str(R.string.str_text_tip_neznan))));
        onView(withId(R.id.tvKolicina)).check(matches(withText("1")));
        onView(withId(R.id.bKolicinaMinus)).check(matches(not(isEnabled())));

        // a) Vsi razlogi za neveljavno kodo
        String[][] neveljavne = {
                {"", str(R.string.err_vnesite_kodo)},
                {"40063813339A1", str(R.string.err_koda_samo_stevke)},
                {"123456789", str(R.string.err_koda_dolzina)},
                {"4006381333932", str(R.string.err_koda_kontrolna)},
        };
        for (String[] primer : neveljavne) {
            onView(withId(R.id.etKoda)).perform(scrollTo(), replaceText(primer[0]));
            closeSoftKeyboard();
            onView(withId(R.id.tvTipKode)).check(matches(withText(str(R.string.str_text_tip_neznan))));
            onView(withId(R.id.bShrani)).perform(scrollTo(), click());
            onView(withId(R.id.tilKoda)).check(matches(hasInputError(primer[1])));
        }
        assertEquals("Neveljavne kode se ne smejo shraniti", 1, vnosDao().countForUser("marija"));

        // b) Veljavna koda z vezaji -> sprotno prepoznana kot EAN-13, napaka izgine
        onView(withId(R.id.etKoda)).perform(scrollTo(), replaceText("4006-3813-33931"));
        onView(withId(R.id.tilKoda)).check(matches(hasNoInputError()));
        onView(withId(R.id.tvTipKode)).check(matches(withText(str(R.string.str_text_tip_kode, "EAN-13"))));

        // c) Izbirnik količine: 1 -> 4 -> 3
        onView(withId(R.id.bKolicinaPlus)).perform(scrollTo(), click(), click(), click());
        onView(withId(R.id.tvKolicina)).check(matches(withText("4")));
        onView(withId(R.id.bKolicinaMinus)).check(matches(isEnabled())).perform(click());
        onView(withId(R.id.tvKolicina)).check(matches(withText("3")));

        onView(withId(R.id.etOpomba)).perform(scrollTo(), replaceText("Mleko 1 l"));
        closeSoftKeyboard();
        onView(withId(R.id.bShrani)).perform(scrollTo(), click());

        onView(withId(R.id.tvStatus)).check(matches(withText(str(R.string.msg_vnos_shranjen, EAN13, 3))));
        // Obrazec je ponastavljen za naslednji vnos
        onView(withId(R.id.etKoda)).check(matches(withText("")));
        onView(withId(R.id.tvKolicina)).check(matches(withText("1")));
        onView(withId(R.id.tvTipKode)).check(matches(withText(str(R.string.str_text_tip_neznan))));

        ERVnos shranjen = vnosDao().getByCode("marija", EAN13);
        assertNotNull(shranjen);
        assertEquals(3, shranjen.getKolicina());
        assertEquals("EAN-13", shranjen.getTip());
        assertEquals("Mleko 1 l", shranjen.getOpomba());

        // d) Ponovni vnos iste kode (brez opombe) -> količina se prišteje, opomba ostane
        onView(withId(R.id.etKoda)).perform(scrollTo(), replaceText(EAN13));
        onView(withId(R.id.bKolicinaPlus)).perform(scrollTo(), click());
        closeSoftKeyboard();
        onView(withId(R.id.bShrani)).perform(scrollTo(), click());

        onView(withId(R.id.tvStatus)).check(matches(withText(str(R.string.msg_vnos_zdruzen, 5))));
        ERVnos zdruzen = vnosDao().getByCode("marija", EAN13);
        assertEquals(5, zdruzen.getKolicina());
        assertEquals("Mleko 1 l", zdruzen.getOpomba());
        assertEquals("Isti kodi ne smeta biti dva zapisa", 2, vnosDao().countForUser("marija"));

        // e) EAN-8 koda
        onView(withId(R.id.etKoda)).perform(scrollTo(), replaceText(EAN8));
        onView(withId(R.id.tvTipKode)).check(matches(withText(str(R.string.str_text_tip_kode, "EAN-8"))));
        closeSoftKeyboard();
        onView(withId(R.id.bShrani)).perform(scrollTo(), click());
        assertEquals("EAN-8", vnosDao().getByCode("marija", EAN8).getTip());

        // f) Prekoračitev skupne količine (990 + 10 > 999) se zavrne, baza ostane nespremenjena
        onView(withId(R.id.etKoda)).perform(scrollTo(), replaceText(EAN13_B));
        for (int i = 0; i < 9; i++) {
            onView(withId(R.id.bKolicinaPlus)).perform(scrollTo(), click());
        }
        onView(withId(R.id.tvKolicina)).check(matches(withText("10")));
        closeSoftKeyboard();
        onView(withId(R.id.bShrani)).perform(scrollTo(), click());
        onView(withId(R.id.tilKoda)).check(matches(
                hasInputError(str(R.string.err_kolicina_max, ManualInputActivity.MAX_SKUPNA_KOLICINA))));
        assertEquals(990, vnosDao().getByCode("marija", EAN13_B).getKolicina());

        // g) Nazaj v glavni meni
        closeSoftKeyboard();
        pressBack();
        onView(withId(R.id.bZgodovina)).check(matches(isDisplayed()));
    }

    // ---------------------------------------------------------------------------------------------
    // TC5: Zgodovina vnosov (ločenost uporabnikov, vrstni red, iskanje, povzetek, brisanje)
    // ---------------------------------------------------------------------------------------------

    /**
     * Uporabnik vidi samo svoje vnose, urejene od najnovejšega. Iskanje filtrira po kodi in
     * opombi (brez razlikovanja velikih/malih črk) in sproti osvežuje povzetek. Brisanje zahteva
     * potrditev; preklic ne izbriše ničesar. Ko je seznam prazen, se prikaže ustrezno sporočilo.
     */
    @Test
    public void tc5_zgodovina_locenostUporabnikovIskanjeInBrisanje() {
        TestHelpers.seedUser("janez", "Janez Novak", "Geslo123", "janez@um.si");
        TestHelpers.seedVnos("marija", EAN13, 5, "Mleko", 1000L);
        TestHelpers.seedVnos("marija", EAN8, 2, "Kruh", 3000L);
        TestHelpers.seedVnos("marija", EAN13_B, 1, "", 2000L);
        TestHelpers.seedVnos("janez", EAN8_TUJ, 7, "Mleko tuje", 4000L);

        scenario = TestHelpers.launchMainFor("marija");
        onView(withId(R.id.bZgodovina)).perform(click());

        // a) Samo Marijini vnosi, najnovejši najprej, pravilen povzetek
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(3)));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(0, hasDescendant(withText(EAN8)))));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(1, hasDescendant(withText(EAN13_B)))));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(2, hasDescendant(withText(EAN13)))));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(2, hasDescendant(withText(
                str(R.string.str_text_vnos_kolicina, 5))))));
        onView(withId(R.id.tvPovzetek)).check(matches(withText(str(R.string.str_text_povzetek, 3, 8))));
        onView(withText(EAN8_TUJ)).check(doesNotExist());

        // b) Iskanje po opombi (male črke) – tuj vnos "Mleko tuje" se ne sme pojaviti
        onView(withId(R.id.etIskanje)).perform(replaceText("mleko"));
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(1)));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(0, hasDescendant(withText(EAN13)))));
        onView(withId(R.id.tvPovzetek)).check(matches(withText(str(R.string.str_text_povzetek, 1, 5))));

        // c) Iskanje po delu kode
        onView(withId(R.id.etIskanje)).perform(replaceText("9638"));
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(1)));
        onView(withId(R.id.rvVnosi)).check(matches(atPosition(0, hasDescendant(withText(EAN8)))));

        // d) Brez zadetkov -> sporočilo namesto seznama
        onView(withId(R.id.etIskanje)).perform(replaceText("xyz"));
        onView(withId(R.id.tvPrazno)).check(matches(isDisplayed()))
                .check(matches(withText(str(R.string.str_text_ni_zadetkov))));
        onView(withId(R.id.rvVnosi)).check(matches(not(isDisplayed())));
        onView(withId(R.id.tvPovzetek)).check(matches(withText(str(R.string.str_text_povzetek, 0, 0))));

        // e) Počiščeno iskanje -> spet vsi vnosi
        onView(withId(R.id.etIskanje)).perform(clearText());
        closeSoftKeyboard();
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(3)));

        // f) Brisanje: preklic ne spremeni ničesar
        onView(withContentDescription(str(R.string.str_desc_izbrisi_vnos, EAN13_B))).perform(click());
        onView(withId(android.R.id.message)).inRoot(isDialog())
                .check(matches(withText(str(R.string.str_text_izbrisi_vnos_vprasanje, EAN13_B))));
        onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(3)));
        assertEquals(3, vnosDao().countForUser("marija"));

        // g) Brisanje s potrditvijo
        onView(withContentDescription(str(R.string.str_desc_izbrisi_vnos, EAN13_B))).perform(click());
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.rvVnosi)).check(matches(hasItemCount(2)));
        onView(withText(EAN13_B)).check(doesNotExist());
        onView(withId(R.id.tvPovzetek)).check(matches(withText(str(R.string.str_text_povzetek, 2, 7))));
        assertNull(vnosDao().getByCode("marija", EAN13_B));
        assertEquals("Vnosi drugih uporabnikov ostanejo", 1, vnosDao().countForUser("janez"));

        // h) Izbris vseh preostalih -> prazno stanje "Ni vnosov."
        for (String koda : new String[]{EAN8, EAN13}) {
            onView(withContentDescription(str(R.string.str_desc_izbrisi_vnos, koda))).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
        }
        onView(withId(R.id.tvPrazno)).check(matches(isDisplayed()))
                .check(matches(withText(str(R.string.str_text_ni_vnosov))));
        assertEquals(0, vnosDao().countForUser("marija"));
    }

    // ---------------------------------------------------------------------------------------------
    // TC6: Profil – urejanje podatkov, menjava gesla in ponovna prijava
    // ---------------------------------------------------------------------------------------------

    /**
     * Uporabnik se prijavi prek UI, v profilu uredi ime in email (z validacijo) ter zamenja geslo
     * (napačno trenutno geslo, šibko geslo, enako geslo, neujemanje). Glavni meni prikaže novo ime,
     * po odjavi pa prijava deluje samo še z novim geslom.
     */
    @Test
    public void tc6_profil_urejanjePodatkovMenjavaGeslaInPonovnaPrijava() {
        scenario = ActivityScenario.launch(LoginActivity.class);
        prijava("marija", "Skrivnost1");
        onView(withId(R.id.tvWelcome))
                .check(matches(withText(str(R.string.str_text_pozdrav, "Marija Horvat"))));

        onView(withId(R.id.bProfil)).perform(click());

        // a) Obrazec je izpolnjen s trenutnimi podatki
        onView(withId(R.id.tvProfilUporabnik)).check(matches(withText("marija")));
        onView(withId(R.id.etProfilIme)).check(matches(withText("Marija Horvat")));
        onView(withId(R.id.etProfilEmail)).check(matches(withText("marija@um.si")));

        // b) Validacija osebnih podatkov
        onView(withId(R.id.etProfilIme)).perform(scrollTo(), replaceText("   "));
        closeSoftKeyboard();
        onView(withId(R.id.bShraniPodatke)).perform(scrollTo(), click());
        onView(withId(R.id.tilProfilIme))
                .check(matches(hasInputError(str(R.string.err_vnesite_ime_priimek))));

        onView(withId(R.id.etProfilIme)).perform(scrollTo(), replaceText("Marija Novak"));
        onView(withId(R.id.etProfilEmail)).perform(scrollTo(), replaceText("marija.novak@"));
        closeSoftKeyboard();
        onView(withId(R.id.bShraniPodatke)).perform(scrollTo(), click());
        onView(withId(R.id.tilProfilIme)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilProfilEmail))
                .check(matches(hasInputError(str(R.string.err_neveljaven_email))));
        assertEquals("Marija Horvat", dao().getReferentByUsername("marija").getRefenazv());

        onView(withId(R.id.etProfilEmail)).perform(scrollTo(), replaceText("marija.novak@um.si"));
        closeSoftKeyboard();
        onView(withId(R.id.bShraniPodatke)).perform(scrollTo(), click());
        onView(withId(R.id.tvProfilStatus)).check(matches(withText(str(R.string.msg_podatki_shranjeni))));
        ERRefe posodobljen = dao().getReferentByUsername("marija");
        assertEquals("Marija Novak", posodobljen.getRefenazv());
        assertEquals("marija.novak@um.si", posodobljen.getEmail());

        // c) Menjava gesla – vsa pravila po vrsti
        menjavaGesla("napacno1", "NovoGeslo2", "NovoGeslo2");
        onView(withId(R.id.tilTrenutnoGeslo))
                .check(matches(hasInputError(str(R.string.err_napacno_trenutno_geslo))));

        menjavaGesla("Skrivnost1", "abc", "abc");
        onView(withId(R.id.tilTrenutnoGeslo)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilNovoGeslo)).check(matches(hasInputError(str(R.string.err_sibko_geslo))));

        menjavaGesla("Skrivnost1", "Skrivnost1", "Skrivnost1");
        onView(withId(R.id.tilNovoGeslo)).check(matches(hasInputError(str(R.string.err_novo_geslo_enako))));

        menjavaGesla("Skrivnost1", "NovoGeslo2", "NovoGeslo3");
        onView(withId(R.id.tilNovoGeslo)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilNovoGesloPonovno))
                .check(matches(hasInputError(str(R.string.err_gesli_nista_enaki))));
        assertEquals("Skrivnost1", dao().getReferentByUsername("marija").getGesl());

        menjavaGesla("Skrivnost1", "NovoGeslo2", "NovoGeslo2");
        onView(withId(R.id.tvProfilStatus)).check(matches(withText(str(R.string.msg_geslo_spremenjeno))));
        onView(withId(R.id.etTrenutnoGeslo)).check(matches(withText("")));
        assertEquals("NovoGeslo2", dao().getReferentByUsername("marija").getGesl());

        // d) Glavni meni prikaže novo ime
        closeSoftKeyboard();
        pressBack();
        onView(withId(R.id.tvWelcome))
                .check(matches(withText(str(R.string.str_text_pozdrav, "Marija Novak"))));

        // e) Po odjavi staro geslo ne deluje več, novo pa
        onView(withId(R.id.bOdjava)).perform(click());
        prijava("marija", "Skrivnost1");
        onView(withId(R.id.tilPassword)).check(matches(hasInputError(str(R.string.err_napacna_prijava))));

        prijava("marija", "NovoGeslo2");
        onView(withId(R.id.tvWelcome))
                .check(matches(withText(str(R.string.str_text_pozdrav, "Marija Novak"))));
    }

    private void prijava(String username, String password) {
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText(username));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText(password));
        closeSoftKeyboard();
        onView(withId(R.id.bLogin)).perform(scrollTo(), click());
    }

    private void menjavaGesla(String trenutno, String novo, String ponovno) {
        onView(withId(R.id.etTrenutnoGeslo)).perform(scrollTo(), replaceText(trenutno));
        onView(withId(R.id.etNovoGeslo)).perform(scrollTo(), replaceText(novo));
        onView(withId(R.id.etNovoGesloPonovno)).perform(scrollTo(), replaceText(ponovno));
        closeSoftKeyboard();
        onView(withId(R.id.bSpremeniGeslo)).perform(scrollTo(), click());
    }
}
