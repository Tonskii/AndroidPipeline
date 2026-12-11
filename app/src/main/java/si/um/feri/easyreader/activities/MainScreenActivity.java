package si.um.feri.easyreader.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import si.um.feri.easyreader.R;

public class MainScreenActivity extends AppCompatActivity {

    public static final String TAG = MainScreenActivity.class.getSimpleName();
    public static final String EXTRA_IME_PRIIMEK = "extra_ime_priimek";

    private MaterialButton bProfil = null;
    private MaterialButton bInfo = null;
    private MaterialButton bCamera = null;
    private MaterialButton bInput = null;
    private MaterialButton bOdjava = null;
    private TextView tvWelcome = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_screen);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Meni");
        }

        tvWelcome = findViewById(R.id.tvWelcome);
        String imePriimek = getIntent().getStringExtra(EXTRA_IME_PRIIMEK);
        if (imePriimek != null) {
            tvWelcome.setText(getString(R.string.str_text_pozdrav, imePriimek));
        }

        bOdjava = findViewById(R.id.bOdjava);
        bOdjava.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logout();
            }
        });

        bProfil = findViewById(R.id.bProfil);
        bProfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        bInfo = findViewById(R.id.bInfo);
        bInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        bCamera = findViewById(R.id.bCamera);
        bCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        bInput = findViewById(R.id.bInput);
        bInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

    }

    private void logout() {
        Intent intent = new Intent(MainScreenActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
