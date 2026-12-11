package si.um.feri.easyreader;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import si.um.feri.easyreader.activities.LoginActivity;
import si.um.feri.easyreader.utils.Constants;

public class SplashScreenActivity extends AppCompatActivity {

    private static final String TAG = SplashScreenActivity.class.getSimpleName();

    public static final int REQUEST_PERMISSION_PACKAGE = 1;
    private static final long SPLASH_WAITTIME_MS = 500;

    private TextView tvSSVersion = null;
    private TextView tvSSStatus = null;
    private ImageButton ibSSLogo = null;
    private ImageButton ibSSPermissions = null;
    private ProgressBar pbSSProgress = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        tvSSVersion = findViewById(R.id.tvSSVersion);
        //tvSSVersion.setText(MPajek.getApplication().getAppVersion());

        tvSSStatus = findViewById(R.id.tvSSStatus);
        setStatus(Constants.STRING_EMPTY);

        ibSSLogo = findViewById(R.id.ibSSLogo);

        ibSSPermissions = findViewById(R.id.ibSSPermissions);
        ibSSPermissions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openAppAndroidSettings();
            }
        });
        ibSSPermissions.setVisibility(View.INVISIBLE);

        pbSSProgress = findViewById(R.id.pbSSProgress);

        // Night mode naredi app preveč črn, ohrani iste barve za night mode kot so za default app
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if(checkPermissions(SplashScreenActivity.this)) {
            initAndStartMain();
        } else {
            showNoPermissions();
        }
    }

    private void setStatus(String text) {
        tvSSStatus.setText(text);
    }

    private void openAppAndroidSettings() {
        Intent intent = new Intent();
        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean denied = false;

        if (permissions != null && grantResults != null) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_DENIED) {
                    Log.w(TAG, "Permission for " + permissions[i] + " was denied!");
                    denied = true;
                } else {
                    Log.w(TAG, "Permission for " + permissions[i] + " was granted!");
                }
            }

            if (denied) {
                showNoPermissions();
            } else {
                initAndStartMain();
            }
        }
    }

    private void showNoPermissions() {
        setStatus("Aplikacija nima urejenih pravic!");
        pbSSProgress.setIndeterminate(false);

        ibSSLogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pbSSProgress.setIndeterminate(true);
                checkPermissions(SplashScreenActivity.this);
                ibSSLogo.setOnClickListener(null); // reset
            }
        });

        ibSSPermissions.setVisibility(View.VISIBLE);
    }

    private void initAndStartMain() {

        //EasyReader.getApplication().appInit();

        Timer t = new Timer("SplashScreenTimer");
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashScreenActivity.this, LoginActivity.class);
                startActivity(intent);
                // Splash ne sme ostati na skladu aktivnosti
                finish();
            }
        }, SPLASH_WAITTIME_MS);

    }

    /**
     * Check for permissions on Camera, GPS, Storage, SMS/MMS
     *
     * @return true if the app has all needed permissions
     */
    public boolean checkPermissions(Activity activity) {
        boolean result = true;
        List<String> permissions = new ArrayList<>();

        int camera = ContextCompat.checkSelfPermission(activity, android.Manifest.permission.CAMERA);
        if (camera != PackageManager.PERMISSION_GRANTED)
            permissions.add(android.Manifest.permission.CAMERA);

        if (permissions.size() > 0) {
            String[] arrayPerm = new String[permissions.size()];
            ActivityCompat.requestPermissions(activity, permissions.toArray(arrayPerm), REQUEST_PERMISSION_PACKAGE);
            result = false;
        }

        return result;
    }



}
