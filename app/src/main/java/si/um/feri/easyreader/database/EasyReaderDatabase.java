package si.um.feri.easyreader.database;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import si.um.feri.easyreader.database.model.dao.RefeDao;
import si.um.feri.easyreader.database.model.dao.VnosDao;
import si.um.feri.easyreader.database.model.tables.ERRefe;
import si.um.feri.easyreader.database.model.tables.ERVnos;

@Database(entities = {ERRefe.class, ERVnos.class}, version = 2, exportSchema = false)
public abstract class EasyReaderDatabase extends RoomDatabase {
    public static final String TAG = EasyReaderDatabase.class.getSimpleName();

    private static EasyReaderDatabase instance;
    private static Context dbContext;

    public abstract RefeDao refeDao();

    public abstract VnosDao vnosDao();

    public static synchronized EasyReaderDatabase getInstance(Context context) {
        dbContext = context.getApplicationContext();

        if (instance == null) {
            instance = Room.databaseBuilder(context, EasyReaderDatabase.class, "EasyReaderDatabase")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .addCallback(roomCallback)
                    .build();
        }
        return instance;
    }

    private static RoomDatabase.Callback roomCallback = new Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Log.i(TAG, "onCreateDB: " + db.getPath());
        }
    };

    public void deleteAllFromRoom() {
        vnosDao().deleteAll();
        refeDao().deleteAllRefe();
    }

}
