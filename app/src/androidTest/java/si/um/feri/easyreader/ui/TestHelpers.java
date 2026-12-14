package si.um.feri.easyreader.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.BoundedMatcher;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.google.android.material.textfield.TextInputLayout;

import org.hamcrest.Description;
import org.hamcrest.Matcher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import si.um.feri.easyreader.activities.MainScreenActivity;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.dao.VnosDao;
import si.um.feri.easyreader.database.model.tables.ERVnos;
import si.um.feri.easyreader.utils.BarcodeUtils;
import si.um.feri.easyreader.utils.Constants;
import si.um.feri.easyreader.database.model.dao.RefeDao;
import si.um.feri.easyreader.database.model.tables.ERRefe;

/**
 * Skupne pomožne metode za UI teste: priprava podatkov, čiščenje stanja in matcherji.
 */
final class TestHelpers {

    private TestHelpers() {
    }

    static Context ctx() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    static String str(int resId, Object... args) {
        return ctx().getString(resId, args);
    }

    static RefeDao dao() {
        return EasyReaderDatabase.getInstance(ctx()).refeDao();
    }

    /** Pobriše vse uporabnike in nastavitve, da je vsak test neodvisen od prejšnjih. */
    static void resetAppState() {
        // Briše vnose in uporabnike
        EasyReaderDatabase.getInstance(ctx()).deleteAllFromRoom();
        // Aplikacija uporablja android.preference.PreferenceManager – ista datoteka kot androidx različica
        PreferenceManager.getDefaultSharedPreferences(ctx()).edit().clear().commit();
    }

    static VnosDao vnosDao() {
        return EasyReaderDatabase.getInstance(ctx()).vnosDao();
    }

    static void seedVnos(String username, String koda, int kolicina, String opomba, long cas) {
        String tip = BarcodeUtils.typeOf(koda);
        if (tip == null) {
            throw new IllegalArgumentException("Neveljavna testna koda: " + koda);
        }
        vnosDao().insert(new ERVnos(username, koda, tip, kolicina, opomba, cas));
    }

    /** Odpre glavni meni neposredno za podanega uporabnika (brez prijave prek UI). */
    static ActivityScenario<MainScreenActivity> launchMainFor(String username) {
        Intent intent = new Intent(ctx(), MainScreenActivity.class);
        intent.putExtra(Constants.EXTRA_UPORABNIK, username);
        return ActivityScenario.launch(intent);
    }

    /** Preveri število elementov v RecyclerView. */
    static Matcher<View> hasItemCount(final int expected) {
        return new BoundedMatcher<View, RecyclerView>(RecyclerView.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("RecyclerView s številom elementov: " + expected);
            }

            @Override
            protected boolean matchesSafely(RecyclerView rv) {
                return rv.getAdapter() != null && rv.getAdapter().getItemCount() == expected;
            }
        };
    }

    /** Preveri, da element RecyclerView na danem mestu ustreza matcherju (npr. vsebuje besedilo). */
    static Matcher<View> atPosition(final int position, final Matcher<View> itemMatcher) {
        return new BoundedMatcher<View, RecyclerView>(RecyclerView.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("element na mestu " + position + ": ");
                itemMatcher.describeTo(description);
            }

            @Override
            protected boolean matchesSafely(RecyclerView rv) {
                RecyclerView.ViewHolder holder = rv.findViewHolderForAdapterPosition(position);
                return holder != null && itemMatcher.matches(holder.itemView);
            }
        };
    }

    static void seedUser(String username, String fullName, String password, String email) {
        dao().insert(new ERRefe(username, fullName, password, email, null));
    }

    /** Zapre vse odprte aktivnosti (tudi tiste, ki jih je aplikacija odprla z novim taskom). */
    static void finishAllActivities() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            List<Activity> all = new ArrayList<>();
            for (Stage stage : EnumSet.of(Stage.PRE_ON_CREATE, Stage.CREATED, Stage.STARTED,
                    Stage.RESUMED, Stage.PAUSED, Stage.STOPPED, Stage.RESTARTED)) {
                Collection<Activity> inStage =
                        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(stage);
                all.addAll(inStage);
            }
            for (Activity a : all) {
                a.finish();
            }
        });
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    /** Preveri, da TextInputLayout prikazuje točno določeno sporočilo o napaki. */
    static Matcher<View> hasInputError(final String expected) {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("TextInputLayout z napako: ").appendValue(expected);
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                CharSequence error = layout.getError();
                return error != null && expected.equals(error.toString());
            }
        };
    }

    /** Preveri, da TextInputLayout NE prikazuje napake. */
    static Matcher<View> hasNoInputError() {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("TextInputLayout brez napake");
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                return layout.getError() == null || layout.getError().length() == 0;
            }
        };
    }
}
