package si.um.feri.easyreader;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import si.um.feri.easyreader.utils.Constants;

public class EasyReader extends Application {
    private static final String TAG = EasyReader.class.getSimpleName();

    // File sistem
    private File fRoot;
    private File fSystem;
    private File fPictures;
    private File fLog;

    private boolean isOnline;

    public Context ctx = null;
    private SharedPreferences sharedPref;

    private boolean isLogin = false;

    private List<String> folderPaths = new ArrayList<>();

    private static EasyReader thisInstance = null;

    public static EasyReader getApplication() {
        return thisInstance;
    }

    public EasyReader() {
        thisInstance = this;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ctx = getApplicationContext();

        Log.d(TAG, "Starting EasyReader app - GLOBAL");

        sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();

    }

    public void appInit() {
        //initLocalFileStructure();

        isOnline = checkOnline();

    }

    private void initLocalFileStructure() {
        //generate root directory
        fRoot = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).getPath(), Constants.DIRECTORY_ROOT);
        fSystem = new File(fRoot.getPath(), Constants.DIRECTORY_SYSTEM);
        fPictures = new File(fRoot.getPath(), Constants.DIRECTORY_PICTURES);
        fLog = new File(fRoot.getPath(), Constants.DIRECTORY_LOG);

        // --> ROOT
        if (!fRoot.exists()) {
            fRoot.mkdir();
        }

        // --> ROOT / ER System
        if (!fSystem.exists()) {
            fSystem.mkdir();
            //setDeviceSynchronized(false); //če morem naret system folder potem vem da če ni baze!
        }

        // --> ROOT / ER Slika
        if (!fPictures.exists()) {
            fPictures.mkdirs();
        }

        //--> ROOT / ER Log
        if (!fLog.exists()) {
            fLog.mkdir();
        }

        folderPaths.add(fRoot.getAbsolutePath());
        folderPaths.add(fSystem.getAbsolutePath());
        folderPaths.add(fPictures.getAbsolutePath());
        folderPaths.add(fLog.getAbsolutePath());
    }

    public String getAppVersion() {
        return Constants.fullName + " ver " + Constants.appVer + "-" + Constants.appBuild + " - dbVer[1]";
    }

    public File getfRoot() {
        return fRoot;
    }

    public File getfSystemPath() {
        return fSystem;
    }

    public File getfLogPath() {
        return fLog;
    }

    public File getfPicturePath() {
        return fPictures;
    }

    public boolean isLogin() {
        return isLogin;
    }

    public boolean checkOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        // 6.6.2022 - preverjanje ali ConnectivityManager sploh obstaja
        if(cm != null) {
            return cm.getActiveNetworkInfo() != null &&
                    cm.getActiveNetworkInfo().isConnected();
        } else {
            return false;
        }

    }

}
