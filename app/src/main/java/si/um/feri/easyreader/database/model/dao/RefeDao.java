package si.um.feri.easyreader.database.model.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import si.um.feri.easyreader.database.model.tables.ERRefe;

@Dao
public interface RefeDao {

    @Insert
    void insert(ERRefe erRefe);

    @Insert
    void insert (List<ERRefe> erRefeList);

    @Update
    void update(ERRefe erRefe);

    @Delete
    void delete(ERRefe erRefe);

    @Query("DELETE FROM Referenti")
    void deleteAllRefe();

    @Query("SELECT * FROM Referenti WHERE REFE = :refe AND GESL = :gesl")
    ERRefe getReferent(String refe, String gesl);

    @Query("SELECT * FROM Referenti WHERE REFE = :refe LIMIT 1")
    ERRefe getReferentByUsername(String refe);

    @Query("SELECT COUNT(*) FROM Referenti")
    int countRefe();


}
