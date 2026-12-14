package si.um.feri.easyreader.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.dao.RefeDao;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.utils.ValidationUtils;

public class RegistracijaActivity extends AppCompatActivity {

    public static final String TAG = RegistracijaActivity.class.getSimpleName();

    private TextInputEditText etImePriimek = null;
    private TextInputEditText etEmail = null;
    private TextInputEditText etUsername = null;
    private TextInputEditText etPassword = null;
    private TextInputEditText etPasswordRepeat = null;
    private TextInputLayout tilImePriimek = null;
    private TextInputLayout tilEmail = null;
    private TextInputLayout tilUsername = null;
    private TextInputLayout tilPassword = null;
    private TextInputLayout tilPasswordRepeat = null;
    private MaterialButton bRegister = null;
    private MaterialButton bBack = null;

    private String sImePriimek = null;
    private String sEmail = null;
    private String sUsername = null;
    private String sPassword = null;
    private String sPasswordRepeat = null;

    private ERRefe noviReferent = null;

    SharedPreferences defaultPrefs = null;
    private static FragmentManager fm = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registracija);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Registracija");
        }

        defaultPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        fm = getSupportFragmentManager();

        etImePriimek = findViewById(R.id.etImePriimek);
        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPasswordRepeat = findViewById(R.id.etPasswordRepeat);
        tilImePriimek = findViewById(R.id.tilImePriimek);
        tilEmail = findViewById(R.id.tilEmail);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        tilPasswordRepeat = findViewById(R.id.tilPasswordRepeat);

        bRegister = findViewById(R.id.bRegister);
        bRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleRegistration();
            }
        });

        bBack = findViewById(R.id.bBack);
        bBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    private void handleRegistration() {
        // Ponastavi stare napake
        clearErrors();

        if (ValidationUtils.isBlank(etImePriimek.getText())) {
            showFieldError(tilImePriimek, etImePriimek, R.string.err_vnesite_ime_priimek);
            return;
        }

        if (ValidationUtils.isBlank(etEmail.getText())) {
            showFieldError(tilEmail, etEmail, R.string.err_vnesite_email);
            return;
        }

        if (!ValidationUtils.isValidEmail(etEmail.getText())) {
            showFieldError(tilEmail, etEmail, R.string.err_neveljaven_email);
            return;
        }

        if (ValidationUtils.isBlank(etUsername.getText())) {
            showFieldError(tilUsername, etUsername, R.string.err_vnesite_uporabnisko_ime);
            return;
        }

        if (ValidationUtils.isBlank(etPassword.getText())) {
            showFieldError(tilPassword, etPassword, R.string.err_vnesite_geslo);
            return;
        }

        if (ValidationUtils.isBlank(etPasswordRepeat.getText())) {
            showFieldError(tilPasswordRepeat, etPasswordRepeat, R.string.err_ponovite_geslo);
            return;
        }

        sImePriimek = ValidationUtils.trimmed(etImePriimek.getText());
        sEmail = ValidationUtils.trimmed(etEmail.getText());
        sUsername = ValidationUtils.trimmed(etUsername.getText());
        sPassword = ValidationUtils.trimmed(etPassword.getText());
        sPasswordRepeat = ValidationUtils.trimmed(etPasswordRepeat.getText());

        if (!ValidationUtils.isStrongPassword(sPassword)) {
            showFieldError(tilPassword, etPassword, R.string.err_sibko_geslo);
            return;
        }

        if (!Objects.equals(sPassword, sPasswordRepeat)) {
            tilPassword.setError(getString(R.string.err_gesli_nista_enaki));
            showFieldError(tilPasswordRepeat, etPasswordRepeat, R.string.err_gesli_nista_enaki);
            return;
        }

        RefeDao dao = EasyReaderDatabase.getInstance(getApplicationContext()).refeDao();
        if (dao.getReferentByUsername(sUsername) != null) {
            showFieldError(tilUsername, etUsername, R.string.err_uporabnik_obstaja);
            return;
        }

        noviReferent = new ERRefe(sUsername, sImePriimek, sPassword, sEmail, null);

        try {
            dao.insert(noviReferent);
            Toast.makeText(getApplicationContext(), "Uspešna registracija!", Toast.LENGTH_LONG).show();
            // Vrnemo se na obstoječi LoginActivity (ne odpiramo nove instance)
            finish();
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "Neuspešna registracija, poskusite ponovno!", Toast.LENGTH_LONG).show();
            Log.e(TAG, "handleRegistration: ", e);
        }
    }

    private void showFieldError(TextInputLayout layout, TextInputEditText field, int messageRes) {
        layout.setError(getString(messageRes));
        field.requestFocus();
    }

    private void clearErrors() {
        tilImePriimek.setError(null);
        tilEmail.setError(null);
        tilUsername.setError(null);
        tilPassword.setError(null);
        tilPasswordRepeat.setError(null);
    }

}
