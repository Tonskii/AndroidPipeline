package si.um.feri.easyreader.database.model.tables;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Vnos črtne kode, ki ga je uporabnik (referent) dodal ročno.
 * Posamezen uporabnik ima lahko isto kodo samo enkrat – ponovni vnos poveča količino.
 */
@Entity(tableName = "Vnosi",
        indices = {@Index(value = {"refe", "koda"}, unique = true)})
public class ERVnos {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    /** Uporabniško ime lastnika vnosa. */
    @ColumnInfo(name = "refe")
    private String refe;

    @ColumnInfo(name = "koda")
    private String koda;

    /** Vrsta kode, npr. "EAN-13" ali "EAN-8". */
    @ColumnInfo(name = "tip")
    private String tip;

    @ColumnInfo(name = "kolicina")
    private int kolicina;

    @ColumnInfo(name = "opomba")
    private String opomba;

    /** Čas zadnje spremembe (epoch millis). */
    @ColumnInfo(name = "cas")
    private long cas;

    public ERVnos(String refe, String koda, String tip, int kolicina, String opomba, long cas) {
        this.refe = refe;
        this.koda = koda;
        this.tip = tip;
        this.kolicina = kolicina;
        this.opomba = opomba;
        this.cas = cas;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRefe() { return refe; }
    public void setRefe(String refe) { this.refe = refe; }
    public String getKoda() { return koda; }
    public void setKoda(String koda) { this.koda = koda; }
    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
    public int getKolicina() { return kolicina; }
    public void setKolicina(int kolicina) { this.kolicina = kolicina; }
    public String getOpomba() { return opomba; }
    public void setOpomba(String opomba) { this.opomba = opomba; }
    public long getCas() { return cas; }
    public void setCas(long cas) { this.cas = cas; }
}
