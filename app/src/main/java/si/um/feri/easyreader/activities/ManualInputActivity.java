package si.um.feri.easyreader.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.dao.VnosDao;
import si.um.feri.easyreader.database.model.tables.ERVnos;
import si.um.feri.easyreader.utils.BarcodeUtils;
import si.um.feri.easyreader.utils.Constants;
import si.um.feri.easyreader.utils.ValidationUtils;

/**
 * Ročni vnos črtne kode: preverjanje EAN-8/EAN-13, izbira količine in opomba.
 * Če uporabnik isto kodo vnese ponovno, se količina prišteje obstoječemu vnosu.
 */
public class ManualInputActivity extends AppCompatActivity {

    public static final int MIN_KOLICINA = 1;
    public static final int MAX_KOLICINA = 99;
    /** Največja skupna količina ene kode (po združevanju vnosov). */
    public static final int MAX_SKUPNA_KOLICINA = 999;

    private String username;
    private int kolicina = MIN_KOLICINA;

    private TextInputLayout tilKoda;
    private TextInputEditText etKoda;
    private TextInputEditText etOpomba;
    private TextView tvTipKode;
    private TextView tvKolicina;
    private TextView tvStatus;
    private MaterialButton bMinus;
    private MaterialButton bPlus;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manual_input);

        username = getIntent().getStringExtra(Constants.EXTRA_UPORABNIK);
        if (username == null) {
            finish();
            return;
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.str_title_rocni_vnos);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        tilKoda = findViewById(R.id.tilKoda);
        etKoda = findViewById(R.id.etKoda);
        etOpomba = findViewById(R.id.etOpomba);
        tvTipKode = findViewById(R.id.tvTipKode);
        tvKolicina = findViewById(R.id.tvKolicina);
        tvStatus = findViewById(R.id.tvStatus);
        bMinus = findViewById(R.id.bKolicinaMinus);
        bPlus = findViewById(R.id.bKolicinaPlus);

        // Sprotni prikaz vrste kode med tipkanjem
        etKoda.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                tilKoda.setError(null);
                String tip = BarcodeUtils.typeOf(s);
                tvTipKode.setText(tip == null
                        ? getString(R.string.str_text_tip_neznan)
                        : getString(R.string.str_text_tip_kode, tip));
            }
        });

        bMinus.setOnClickListener(v -> setKolicina(kolicina - 1));
        bPlus.setOnClickListener(v -> setKolicina(kolicina + 1));
        setKolicina(MIN_KOLICINA);

        MaterialButton bShrani = findViewById(R.id.bShrani);
        bShrani.setOnClickListener(v -> shrani());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void setKolicina(int value) {
        kolicina = Math.max(MIN_KOLICINA, Math.min(MAX_KOLICINA, value));
        tvKolicina.setText(String.valueOf(kolicina));
        bMinus.setEnabled(kolicina > MIN_KOLICINA);
        bPlus.setEnabled(kolicina < MAX_KOLICINA);
    }

    private void shrani() {
        tilKoda.setError(null);
        tvStatus.setText(null);

        BarcodeUtils.Result result = BarcodeUtils.validate(etKoda.getText());
        switch (result) {
            case EMPTY:
                showCodeError(R.string.err_vnesite_kodo);
                return;
            case NOT_DIGITS:
                showCodeError(R.string.err_koda_samo_stevke);
                return;
            case BAD_LENGTH:
                showCodeError(R.string.err_koda_dolzina);
                return;
            case BAD_CHECKSUM:
                showCodeError(R.string.err_koda_kontrolna);
                return;
            case OK:
            default:
                break;
        }

        String koda = BarcodeUtils.normalize(etKoda.getText());
        String tip = BarcodeUtils.typeOf(koda);
        String opomba = ValidationUtils.trimmed(etOpomba.getText());
        long now = System.currentTimeMillis();

        VnosDao dao = EasyReaderDatabase.getInstance(getApplicationContext()).vnosDao();
        ERVnos obstojeci = dao.getByCode(username, koda);

        if (obstojeci != null) {
            int skupaj = obstojeci.getKolicina() + kolicina;
            if (skupaj > MAX_SKUPNA_KOLICINA) {
                tilKoda.setError(getString(R.string.err_kolicina_max, MAX_SKUPNA_KOLICINA));
                return;
            }
            obstojeci.setKolicina(skupaj);
            if (!opomba.isEmpty()) {
                obstojeci.setOpomba(opomba);
            }
            obstojeci.setCas(now);
            dao.update(obstojeci);
            tvStatus.setText(getString(R.string.msg_vnos_zdruzen, skupaj));
        } else {
            dao.insert(new ERVnos(username, koda, tip, kolicina, opomba, now));
            tvStatus.setText(getString(R.string.msg_vnos_shranjen, koda, kolicina));
        }

        // Obrazec pripravimo za naslednji vnos
        etKoda.setText(null);
        etOpomba.setText(null);
        setKolicina(MIN_KOLICINA);
        etKoda.requestFocus();
    }

    private void showCodeError(int messageRes) {
        tilKoda.setError(getString(messageRes));
        etKoda.requestFocus();
    }
}
