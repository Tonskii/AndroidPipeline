package si.um.feri.easyreader.database.model.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import si.um.feri.easyreader.database.model.tables.ERVnos;

@Dao
public interface VnosDao {

    @Insert
    long insert(ERVnos vnos);

    @Update
    void update(ERVnos vnos);

    @Delete
    void delete(ERVnos vnos);

    @Query("DELETE FROM Vnosi")
    void deleteAll();

    @Query("SELECT * FROM Vnosi WHERE refe = :refe AND koda = :koda LIMIT 1")
    ERVnos getByCode(String refe, String koda);

    @Query("SELECT * FROM Vnosi WHERE id = :id")
    ERVnos getById(int id);

    /** Vnosi uporabnika, najnovejši najprej; filter išče po kodi ali opombi (prazen filter = vse). */
    @Query("SELECT * FROM Vnosi WHERE refe = :refe AND (:filter = '' OR koda LIKE '%' || :filter || '%' "
            + "OR opomba LIKE '%' || :filter || '%') ORDER BY cas DESC, id DESC")
    List<ERVnos> getForUser(String refe, String filter);

    @Query("SELECT COUNT(*) FROM Vnosi WHERE refe = :refe")
    int countForUser(String refe);

    @Query("SELECT COALESCE(SUM(kolicina), 0) FROM Vnosi WHERE refe = :refe")
    int sumQuantityForUser(String refe);
}
