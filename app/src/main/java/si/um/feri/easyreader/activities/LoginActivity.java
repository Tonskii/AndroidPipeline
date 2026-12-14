package si.um.feri.easyreader.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutionException;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.utils.Constants;
import si.um.feri.easyreader.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity implements CompoundButton.OnCheckedChangeListener{

    public static final String TAG = LoginActivity.class.getSimpleName();

    private TextInputEditText etUserName = null;
    private TextInputEditText etPassword = null;
    private TextInputLayout tilUsername = null;
    private TextInputLayout tilPassword = null;
    private CheckBox chkRememberUser = null;
    private MaterialButton bLogin = null;
    private MaterialButton bRegister = null;

    private String username;
    private String password;
    private ERRefe checkUser = null;

    SharedPreferences defaultPrefs = null;
    private static FragmentManager fm = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        defaultPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        fm = getSupportFragmentManager();

        etUserName = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);

        chkRememberUser = findViewById(R.id.chkRememberUser);
        chkRememberUser.setOnCheckedChangeListener(this);
        chkRememberUser.setChecked(defaultPrefs.getBoolean(getString(R.string.share_pref_key_zapomni_uporabnika), true));

        if (defaultPrefs.getString(getString(R.string.share_pref_key_uporabnisko_ime), null) != null) {
            etUserName.setText(defaultPrefs.getString(getString(R.string.share_pref_key_uporabnisko_ime), null));
        }

        bLogin = findViewById(R.id.bLogin);
        bLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleLogin();
            }
        });

        bRegister = findViewById(R.id.bRegister);
        bRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, RegistracijaActivity.class);
                startActivity(intent);
            }
        });

    }

    // Onemogoči prehod nazaj na SplashScreen
    @Override
    public void onBackPressed() {
        //super.onBackPressed();
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
        if (compoundButton.getId() == R.id.chkRememberUser) {
            if (isChecked) {
                defaultPrefs.edit().putBoolean(getString(R.string.share_pref_key_zapomni_uporabnika), true).apply();
            } else {
                defaultPrefs.edit().putBoolean(getString(R.string.share_pref_key_zapomni_uporabnika), false).apply();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ob vrnitvi na prijavo (npr. po registraciji) geslo vedno pobrišemo
        etPassword.setText(null);
        tilPassword.setError(null);
    }

    private void handleLogin() {
        tilUsername.setError(null);
        tilPassword.setError(null);

        if (ValidationUtils.isBlank(etUserName.getText())) {
            tilUsername.setError(getString(R.string.err_vnesite_uporabnisko_ime));
            etUserName.requestFocus();
            return;
        }

        if (ValidationUtils.isBlank(etPassword.getText())) {
            tilPassword.setError(getString(R.string.err_vnesite_geslo));
            etPassword.requestFocus();
            return;
        }

        username = ValidationUtils.trimmed(etUserName.getText());
        password = ValidationUtils.trimmed(etPassword.getText());

        try {
            checkUser = getIfReferentExists();
            if (checkUser != null) {
                if (chkRememberUser.isChecked()) {
                    defaultPrefs.edit().putString(getString(R.string.share_pref_key_uporabnisko_ime), username).apply();
                } else {
                    defaultPrefs.edit().remove(getString(R.string.share_pref_key_uporabnisko_ime)).apply();
                }

                Intent intent = new Intent(LoginActivity.this, MainScreenActivity.class);
                intent.putExtra(Constants.EXTRA_UPORABNIK, checkUser.getRefe());
                startActivity(intent);
                finish();

            } else {
                etPassword.setText(null);
                tilPassword.setError(getString(R.string.err_napacna_prijava));
                etPassword.requestFocus();
                Toast.makeText(getApplicationContext(), "Uporabnik ne obstaja, preverite uporabniško ime in geslo!", Toast.LENGTH_LONG).show();
            }
        } catch (ExecutionException | InterruptedException e) {
            Log.e(TAG, "handleLogin: ", e);
        }

    }

    private ERRefe getIfReferentExists() throws ExecutionException, InterruptedException {
        return new GetIfReferentExistsAsyncTask().execute().get();
    }

    private class GetIfReferentExistsAsyncTask extends AsyncTask<Void, Void, ERRefe> {

        @Override
        protected ERRefe doInBackground(Void... voids) {
            return EasyReaderDatabase.getInstance(getApplicationContext()).refeDao().getReferent(username, password);
        }
    }

}