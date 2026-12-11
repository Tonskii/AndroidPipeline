package si.um.feri.easyreader.database.model.tables;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Referenti")
public class ERRefe {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "refe")
    private String refe;

    @ColumnInfo(name = "refenazv")
    private String refenazv;

    @ColumnInfo(name = "gesl")
    private String gesl;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "gsm")
    private String gsm;

    public ERRefe(String refe, String refenazv, String gesl, String email, String gsm) {
        this.refe = refe;
        this.refenazv = refenazv;
        this.gesl = gesl;
        this.email = email;
        this.gsm = gsm;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRefe() {
        return refe;
    }

    public void setRefe(String refe) {
        this.refe = refe;
    }

    public String getRefenazv() {
        return refenazv;
    }

    public void setRefenazv(String refenazv) {
        this.refenazv = refenazv;
    }

    public String getGesl() {
        return gesl;
    }

    public void setGesl(String gesl) {
        this.gesl = gesl;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGsm() {
        return gsm;
    }

    public void setGsm(String gsm) {
        this.gsm = gsm;
    }

}
