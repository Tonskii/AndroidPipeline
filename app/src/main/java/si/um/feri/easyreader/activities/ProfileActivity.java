package si.um.feri.easyreader.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.dao.RefeDao;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.utils.Constants;
import si.um.feri.easyreader.utils.ValidationUtils;

/**
 * Profil prijavljenega uporabnika: urejanje imena in emaila ter menjava gesla.
 */
public class ProfileActivity extends AppCompatActivity {

    private RefeDao dao;
    private ERRefe user;

    private TextInputLayout tilIme;
    private TextInputLayout tilEmail;
    private TextInputLayout tilTrenutno;
    private TextInputLayout tilNovo;
    private TextInputLayout tilNovoPonovno;
    private TextInputEditText etIme;
    private TextInputEditText etEmail;
    private TextInputEditText etTrenutno;
    private TextInputEditText etNovo;
    private TextInputEditText etNovoPonovno;
    private TextView tvStatus;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dao = EasyReaderDatabase.getInstance(getApplicationContext()).refeDao();
        String username = getIntent().getStringExtra(Constants.EXTRA_UPORABNIK);
        user = username == null ? null : dao.getReferentByUsername(username);
        if (user == null) {
            finish();
            return;
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.str_title_profil);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        tilIme = findViewById(R.id.tilProfilIme);
        tilEmail = findViewById(R.id.tilProfilEmail);
        tilTrenutno = findViewById(R.id.tilTrenutnoGeslo);
        tilNovo = findViewById(R.id.tilNovoGeslo);
        tilNovoPonovno = findViewById(R.id.tilNovoGesloPonovno);
        etIme = findViewById(R.id.etProfilIme);
        etEmail = findViewById(R.id.etProfilEmail);
        etTrenutno = findViewById(R.id.etTrenutnoGeslo);
        etNovo = findViewById(R.id.etNovoGeslo);
        etNovoPonovno = findViewById(R.id.etNovoGesloPonovno);
        tvStatus = findViewById(R.id.tvProfilStatus);

        TextView tvUporabnik = findViewById(R.id.tvProfilUporabnik);
        tvUporabnik.setText(user.getRefe());
        etIme.setText(user.getRefenazv());
        etEmail.setText(user.getEmail());

        MaterialButton bShraniPodatke = findViewById(R.id.bShraniPodatke);
        bShraniPodatke.setOnClickListener(v -> shraniPodatke());

        MaterialButton bSpremeniGeslo = findViewById(R.id.bSpremeniGeslo);
        bSpremeniGeslo.setOnClickListener(v -> spremeniGeslo());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void shraniPodatke() {
        tilIme.setError(null);
        tilEmail.setError(null);
        tvStatus.setText(null);

        if (ValidationUtils.isBlank(etIme.getText())) {
            tilIme.setError(getString(R.string.err_vnesite_ime_priimek));
            return;
        }
        if (!ValidationUtils.isValidEmail(etEmail.getText())) {
            tilEmail.setError(getString(R.string.err_neveljaven_email));
            return;
        }

        user.setRefenazv(ValidationUtils.trimmed(etIme.getText()));
        user.setEmail(ValidationUtils.trimmed(etEmail.getText()));
        dao.update(user);
        tvStatus.setText(R.string.msg_podatki_shranjeni);
    }

    private void spremeniGeslo() {
        tilTrenutno.setError(null);
        tilNovo.setError(null);
        tilNovoPonovno.setError(null);
        tvStatus.setText(null);

        String trenutno = etTrenutno.getText() == null ? "" : etTrenutno.getText().toString();
        String novo = etNovo.getText() == null ? "" : etNovo.getText().toString();
        String ponovno = etNovoPonovno.getText() == null ? "" : etNovoPonovno.getText().toString();

        if (!trenutno.equals(user.getGesl())) {
            tilTrenutno.setError(getString(R.string.err_napacno_trenutno_geslo));
            return;
        }
        if (!ValidationUtils.isStrongPassword(novo)) {
            tilNovo.setError(getString(R.string.err_sibko_geslo));
            return;
        }
        if (novo.equals(trenutno)) {
            tilNovo.setError(getString(R.string.err_novo_geslo_enako));
            return;
        }
        if (!novo.equals(ponovno)) {
            tilNovoPonovno.setError(getString(R.string.err_gesli_nista_enaki));
            return;
        }

        user.setGesl(novo);
        dao.update(user);
        etTrenutno.setText(null);
        etNovo.setText(null);
        etNovoPonovno.setText(null);
        tvStatus.setText(R.string.msg_geslo_spremenjeno);
    }
}
