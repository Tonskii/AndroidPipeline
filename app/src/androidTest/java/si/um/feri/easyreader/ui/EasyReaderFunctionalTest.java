package si.um.feri.easyreader.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static si.um.feri.easyreader.ui.TestHelpers.dao;
import static si.um.feri.easyreader.ui.TestHelpers.hasInputError;
import static si.um.feri.easyreader.ui.TestHelpers.hasNoInputError;
import static si.um.feri.easyreader.ui.TestHelpers.str;

import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.activities.LoginActivity;
import si.um.feri.easyreader.database.model.tables.ERRefe;

/**
 * Funkcionalni (end-to-end) UI testi aplikacije EasyReader z ogrodjem Espresso.
 *
 * <p>Vsak test začne s prazno bazo in praznimi nastavitvami, zato so testi med seboj neodvisni
 * in jih je mogoče poganjati v poljubnem vrstnem redu.</p>
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class EasyReaderFunctionalTest {

    private ActivityScenario<LoginActivity> scenario;

    @Before
    public void setUp() {
        TestHelpers.resetAppState();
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
    // TC1: Celoten uporabniški tok – registracija → prijava → glavni meni → odjava
    // ---------------------------------------------------------------------------------------------

    /**
     * Nov uporabnik se registrira, prijavi z "Zapomni si uporabnika", vidi glavni meni s
     * personaliziranim pozdravom in se odjavi. Preverimo tudi, da je zapis v bazi pravilen in
     * da se uporabniško ime ob ponovnem prikazu prijave samodejno izpolni, geslo pa ne.
     */
    @Test
    public void tc1_registracijaPrijavaInOdjava_celotenUporabniskiTok() {
        scenario = ActivityScenario.launch(LoginActivity.class);

        // 1) Prijavni zaslon -> registracija
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo()).check(matches(isDisplayed()));

        // 2) Izpolni registracijski obrazec (vključno s presledki, ki jih mora aplikacija obrezati)
        onView(withId(R.id.etImePriimek)).perform(scrollTo(), replaceText("  Janez Novak  "));
        onView(withId(R.id.etEmail)).perform(scrollTo(), replaceText("janez.novak@student.um.si"));
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("jnovak"));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText("Geslo123!"));
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo(), replaceText("Geslo123!"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());

        // 3) Po uspešni registraciji smo spet na prijavi
        onView(withId(R.id.bLogin)).perform(scrollTo()).check(matches(isDisplayed()));

        // ... in uporabnik je pravilno shranjen v Room bazo
        assertEquals(1, dao().countRefe());
        ERRefe saved = dao().getReferentByUsername("jnovak");
        assertNotNull("Uporabnik ni bil shranjen v bazo", saved);
        assertEquals("Janez Novak", saved.getRefenazv());
        assertEquals("janez.novak@student.um.si", saved.getEmail());
        assertEquals("Geslo123!", saved.getGesl());

        // 4) Prijava z novim računom; "Zapomni si uporabnika" je privzeto obkljukan
        onView(withId(R.id.chkRememberUser)).perform(scrollTo()).check(matches(isChecked()));
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("jnovak"));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText("Geslo123!"));
        closeSoftKeyboard();
        onView(withId(R.id.bLogin)).perform(scrollTo(), click());

        // 5) Glavni meni z vsemi funkcijami in personaliziranim pozdravom
        onView(withId(R.id.bCamera)).check(matches(isDisplayed()));
        onView(withId(R.id.bInput)).check(matches(isDisplayed()));
        onView(withId(R.id.bProfil)).check(matches(isDisplayed()));
        onView(withId(R.id.bInfo)).check(matches(isDisplayed()));
        onView(withId(R.id.tvWelcome))
                .check(matches(withText(str(R.string.str_text_pozdrav, "Janez Novak"))));

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(TestHelpers.ctx());
        assertEquals("jnovak",
                prefs.getString(str(R.string.share_pref_key_uporabnisko_ime), null));

        // 6) Odjava -> prijavni zaslon z zapomnjenim uporabnikom in praznim geslom
        onView(withId(R.id.bOdjava)).perform(click());
        onView(withId(R.id.bLogin)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.etUsername)).check(matches(withText("jnovak")));
        onView(withId(R.id.etPassword)).check(matches(withText("")));
        onView(withId(R.id.chkRememberUser)).check(matches(isChecked()));
    }

    // ---------------------------------------------------------------------------------------------
    // TC2: Validacija registracijskega obrazca (vsa pravila + podvojeno uporabniško ime)
    // ---------------------------------------------------------------------------------------------

    /**
     * Postopno preverimo vsa validacijska pravila registracije v pravilnem vrstnem redu:
     * prazna polja, neveljaven email, uporabniško ime iz samih presledkov, šibko geslo, neujemanje gesel in
     * že zasedeno uporabniško ime. Dokler je obrazec neveljaven, se v bazo ne sme nič zapisati;
     * šele popravljen obrazec ustvari novega uporabnika.
     */
    @Test
    public void tc2_registracija_validacijaVsehPravilInPodvojenoUporabniskoIme() {
        TestHelpers.seedUser("obstojeci", "Obstoječi Uporabnik", "Staro123", "obst@um.si");

        scenario = ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());

        // a) Popolnoma prazen obrazec -> napaka samo na prvem polju
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilImePriimek))
                .check(matches(hasInputError(str(R.string.err_vnesite_ime_priimek))));
        onView(withId(R.id.tilEmail)).check(matches(hasNoInputError()));

        // b) Neveljaven email
        onView(withId(R.id.etImePriimek)).perform(scrollTo(), replaceText("Ana Kovač"));
        onView(withId(R.id.etEmail)).perform(scrollTo(), replaceText("ana.kovac@"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilImePriimek)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilEmail))
                .check(matches(hasInputError(str(R.string.err_neveljaven_email))));

        // c) Uporabniško ime iz samih presledkov se šteje kot prazno
        onView(withId(R.id.etEmail)).perform(scrollTo(), replaceText("ana.kovac@feri.um.si"));
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("    "));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilEmail)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilUsername))
                .check(matches(hasInputError(str(R.string.err_vnesite_uporabnisko_ime))));

        // d) Šibko geslo (manj kot 6 znakov, brez številke)
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("  obstojeci "));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText("abc"));
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo(), replaceText("abc"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilUsername)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilPassword))
                .check(matches(hasInputError(str(R.string.err_sibko_geslo))));

        // e) Gesli se ne ujemata
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("  obstojeci "));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText("Geslo123"));
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo(), replaceText("Geslo124"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilPassword))
                .check(matches(hasInputError(str(R.string.err_gesli_nista_enaki))));
        onView(withId(R.id.tilPasswordRepeat))
                .check(matches(hasInputError(str(R.string.err_gesli_nista_enaki))));

        // f) Gesli se ujemata, a uporabniško ime (po obrezovanju) že obstaja
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo(), replaceText("Geslo123"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());
        onView(withId(R.id.tilPassword)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilUsername))
                .check(matches(hasInputError(str(R.string.err_uporabnik_obstaja))));

        // Ves čas ostajamo na registraciji, baza pa je nespremenjena (obstoječi račun ni prepisan)
        onView(withId(R.id.etPasswordRepeat)).perform(scrollTo()).check(matches(isDisplayed()));
        assertEquals(1, dao().countRefe());
        assertEquals("Staro123", dao().getReferentByUsername("obstojeci").getGesl());

        // g) Popravljeno uporabniško ime -> uspešna registracija in vrnitev na prijavo
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("akovac"));
        closeSoftKeyboard();
        onView(withId(R.id.bRegister)).perform(scrollTo(), click());

        onView(withId(R.id.bLogin)).perform(scrollTo()).check(matches(isDisplayed()));
        assertEquals(2, dao().countRefe());
        ERRefe novi = dao().getReferentByUsername("akovac");
        assertNotNull(novi);
        assertEquals("Ana Kovač", novi.getRefenazv());
        assertEquals("ana.kovac@feri.um.si", novi.getEmail());
    }

    // ---------------------------------------------------------------------------------------------
    // TC3: Prijava – napačni podatki (več kombinacij) in onemogočen "Zapomni si uporabnika"
    // ---------------------------------------------------------------------------------------------

    /**
     * Preverimo obvezna polja na prijavi, nato podatkovno voden niz napačnih kombinacij
     * (velike/male črke, neznan uporabnik, napačno geslo), ki morajo vse ostati na prijavi in
     * počistiti geslo. Na koncu se prijavimo z obrezanim uporabniškim imenom in izklopljenim
     * "Zapomni si uporabnika" ter po odjavi preverimo, da se ime NI zapomnilo.
     */
    @Test
    public void tc3_prijava_napacniPodatkiInIzklopljenoZapomniSiUporabnika() {
        TestHelpers.seedUser("marija", "Marija Horvat", "Skrivnost1", "marija@um.si");
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(TestHelpers.ctx());
        String keyUser = str(R.string.share_pref_key_uporabnisko_ime);

        scenario = ActivityScenario.launch(LoginActivity.class);

        // a) Obvezna polja
        onView(withId(R.id.bLogin)).perform(scrollTo(), click());
        onView(withId(R.id.tilUsername))
                .check(matches(hasInputError(str(R.string.err_vnesite_uporabnisko_ime))));

        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("marija"));
        closeSoftKeyboard();
        onView(withId(R.id.bLogin)).perform(scrollTo(), click());
        onView(withId(R.id.tilUsername)).check(matches(hasNoInputError()));
        onView(withId(R.id.tilPassword))
                .check(matches(hasInputError(str(R.string.err_vnesite_geslo))));

        // b) Podatkovno voden niz napačnih prijav
        String[][] napacnePrijave = {
                {"marija", "skrivnost1"},   // geslo je občutljivo na velike/male črke
                {"Marija", "Skrivnost1"},   // uporabniško ime je občutljivo na velike/male črke
                {"neznan", "Skrivnost1"},   // uporabnik ne obstaja
                {"marija", "Skrivnost12"},  // napačno geslo
        };
        for (String[] prijava : napacnePrijave) {
            onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText(prijava[0]));
            onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText(prijava[1]));
            closeSoftKeyboard();
            onView(withId(R.id.bLogin)).perform(scrollTo(), click());

            onView(withId(R.id.tilPassword))
                    .check(matches(hasInputError(str(R.string.err_napacna_prijava))));
            onView(withId(R.id.etPassword)).check(matches(withText("")));
            onView(withId(R.id.bLogin)).perform(scrollTo()).check(matches(isDisplayed()));
            assertNull("Neuspešna prijava ne sme shraniti uporabnika", prefs.getString(keyUser, null));
        }

        // c) Izklop "Zapomni si uporabnika" in uspešna prijava z obrezanim uporabniškim imenom
        onView(withId(R.id.chkRememberUser)).perform(scrollTo()).check(matches(isChecked()));
        onView(withId(R.id.chkRememberUser)).perform(click()).check(matches(isNotChecked()));
        onView(withId(R.id.etUsername)).perform(scrollTo(), replaceText("   marija   "));
        onView(withId(R.id.etPassword)).perform(scrollTo(), replaceText("Skrivnost1"));
        closeSoftKeyboard();
        onView(withId(R.id.bLogin)).perform(scrollTo(), click());

        onView(withId(R.id.tvWelcome))
                .check(matches(withText(str(R.string.str_text_pozdrav, "Marija Horvat"))));
        assertFalse(prefs.getBoolean(str(R.string.share_pref_key_zapomni_uporabnika), true));
        assertTrue("Uporabniško ime ne sme biti shranjeno", !prefs.contains(keyUser));

        // d) Po odjavi je prijavni obrazec prazen, kljukica pa ostane izklopljena
        onView(withId(R.id.bOdjava)).perform(click());
        onView(withId(R.id.bLogin)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.etUsername)).check(matches(withText("")));
        onView(withId(R.id.chkRememberUser)).check(matches(isNotChecked()));
    }
}
