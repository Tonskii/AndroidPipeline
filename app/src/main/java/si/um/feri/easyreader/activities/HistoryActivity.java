package si.um.feri.easyreader.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import si.um.feri.easyreader.R;
import si.um.feri.easyreader.database.EasyReaderDatabase;
import si.um.feri.easyreader.database.model.dao.VnosDao;
import si.um.feri.easyreader.database.model.tables.ERVnos;
import si.um.feri.easyreader.utils.Constants;
import si.um.feri.easyreader.utils.ValidationUtils;

/**
 * Zgodovina vnosov prijavljenega uporabnika: iskanje, povzetek in brisanje s potrditvijo.
 */
public class HistoryActivity extends AppCompatActivity {

    private String username;
    private VnosDao dao;
    private final VnosAdapter adapter = new VnosAdapter();

    private TextInputEditText etIskanje;
    private TextView tvPovzetek;
    private TextView tvPrazno;
    private RecyclerView rvVnosi;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        username = getIntent().getStringExtra(Constants.EXTRA_UPORABNIK);
        if (username == null) {
            finish();
            return;
        }

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.str_text_zgodovina);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        dao = EasyReaderDatabase.getInstance(getApplicationContext()).vnosDao();

        etIskanje = findViewById(R.id.etIskanje);
        tvPovzetek = findViewById(R.id.tvPovzetek);
        tvPrazno = findViewById(R.id.tvPrazno);
        rvVnosi = findViewById(R.id.rvVnosi);

        rvVnosi.setLayoutManager(new LinearLayoutManager(this));
        rvVnosi.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvVnosi.setAdapter(adapter);

        etIskanje.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                reload();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dao != null) {
            reload();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void reload() {
        String filter = ValidationUtils.trimmed(etIskanje.getText());
        List<ERVnos> vnosi = dao.getForUser(username, filter);
        adapter.setItems(vnosi);

        int kosov = 0;
        for (ERVnos v : vnosi) {
            kosov += v.getKolicina();
        }
        tvPovzetek.setText(getString(R.string.str_text_povzetek, vnosi.size(), kosov));

        boolean empty = vnosi.isEmpty();
        tvPrazno.setText(filter.isEmpty() ? R.string.str_text_ni_vnosov : R.string.str_text_ni_zadetkov);
        tvPrazno.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvVnosi.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void confirmDelete(ERVnos vnos) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.str_title_izbrisi_vnos)
                .setMessage(getString(R.string.str_text_izbrisi_vnos_vprasanje, vnos.getKoda()))
                .setPositiveButton(R.string.str_text_izbrisi, (d, w) -> {
                    dao.delete(vnos);
                    reload();
                })
                .setNegativeButton(R.string.str_text_preklici, null)
                .show();
    }

    private class VnosAdapter extends RecyclerView.Adapter<VnosAdapter.Holder> {

        private final List<ERVnos> items = new ArrayList<>();

        void setItems(List<ERVnos> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vnos, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            ERVnos vnos = items.get(position);
            holder.tvKoda.setText(vnos.getKoda());
            holder.tvTip.setText(vnos.getTip());
            holder.tvOpomba.setText(vnos.getOpomba());
            holder.tvOpomba.setVisibility(ValidationUtils.isBlank(vnos.getOpomba()) ? View.GONE : View.VISIBLE);
            holder.tvKolicina.setText(getString(R.string.str_text_vnos_kolicina, vnos.getKolicina()));
            // Opis za dostopnost (bralniki zaslona) – hkrati omogoča zanesljivo iskanje gumba v testih
            holder.bIzbrisi.setContentDescription(getString(R.string.str_desc_izbrisi_vnos, vnos.getKoda()));
            holder.bIzbrisi.setOnClickListener(v -> confirmDelete(vnos));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView tvKoda;
            final TextView tvTip;
            final TextView tvOpomba;
            final TextView tvKolicina;
            final ImageButton bIzbrisi;

            Holder(@NonNull View itemView) {
                super(itemView);
                tvKoda = itemView.findViewById(R.id.tvItemKoda);
                tvTip = itemView.findViewById(R.id.tvItemTip);
                tvOpomba = itemView.findViewById(R.id.tvItemOpomba);
                tvKolicina = itemView.findViewById(R.id.tvItemKolicina);
                bIzbrisi = itemView.findViewById(R.id.bItemIzbrisi);
            }
        }
    }
}
