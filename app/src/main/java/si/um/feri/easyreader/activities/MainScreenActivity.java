package si.um.feri.easyreader.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import si.um.feri.easyreader.BuildConfig;
import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.utils.Constants;

public class MainScreenActivity extends AppCompatActivity {

    public static final String TAG = MainScreenActivity.class.getSimpleName();

    private String username = null;
    private TextView tvWelcome = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_screen);

        username = getIntent().getStringExtra(Constants.EXTRA_UPORABNIK);
        if (username == null) {
            // Brez prijavljenega uporabnika glavni meni nima smisla
            logout();
            return;
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Meni");
        }

        tvWelcome = findViewById(R.id.tvWelcome);

        MaterialButton bOdjava = findViewById(R.id.bOdjava);
        bOdjava.setOnClickListener(v -> logout());

        MaterialButton bProfil = findViewById(R.id.bProfil);
        bProfil.setOnClickListener(v -> openForUser(ProfileActivity.class));

        MaterialButton bInfo = findViewById(R.id.bInfo);
        bInfo.setOnClickListener(v -> new AlertDialog.Builder(MainScreenActivity.this)
                .setTitle(R.string.str_text_info)
                .setMessage(getString(R.string.str_text_info_vsebina, BuildConfig.VERSION_NAME))
                .setPositiveButton(android.R.string.ok, null)
                .show());

        MaterialButton bCamera = findViewById(R.id.bCamera);
        bCamera.setOnClickListener(v -> Toast.makeText(getApplicationContext(),
                R.string.str_text_kamera_ni_na_voljo, Toast.LENGTH_SHORT).show());

        MaterialButton bInput = findViewById(R.id.bInput);
        bInput.setOnClickListener(v -> openForUser(ManualInputActivity.class));

        MaterialButton bZgodovina = findViewById(R.id.bZgodovina);
        bZgodovina.setOnClickListener(v -> openForUser(HistoryActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (username == null) {
            return;
        }
        // Pozdrav osvežimo ob vsakem prikazu, da se pozna sprememba imena v profilu
        ERRefe user = EasyReaderDatabase.getInstance(getApplicationContext())
                .refeDao().getReferentByUsername(username);
        if (user == null) {
            logout();
            return;
        }
        tvWelcome.setText(getString(R.string.str_text_pozdrav, user.getRefenazv()));
    }

    private void openForUser(Class<?> activity) {
        Intent intent = new Intent(MainScreenActivity.this, activity);
        intent.putExtra(Constants.EXTRA_UPORABNIK, username);
        startActivity(intent);
    }

    private void logout() {
        Intent intent = new Intent(MainScreenActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
