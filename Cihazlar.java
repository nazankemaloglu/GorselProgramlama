package com.example.servistakip;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class Cihazlar extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cihazlar);

        ListView lvCihazlar = findViewById(R.id.lv_cihazlar);
        TextView tvListeMesaji = findViewById(R.id.tv_liste_mesaji);
        Button btnYeniCihaz = findViewById(R.id.btn_yeni_cihaz);

        String tc = getSharedPreferences("servis_oturum", MODE_PRIVATE)
                .getString("tc", null);

        if (tc == null) {
            Toast.makeText(this, "Önce giriş yapınız.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayList<String> cihazSatirlari = new ArrayList<>();
        ArrayList<Long> cihazIdleri = new ArrayList<>();

        try (SQLiteDatabase db = openOrCreateDatabase(
                "servis_veritabani.db", MODE_PRIVATE, null)) {

            String cihazSahibi;
            int rol;

            try (Cursor hesap = db.rawQuery(
                    "SELECT ad, soyad, rol FROM kullanicilar WHERE tc = ?",
                    new String[]{tc})) {

                if (!hesap.moveToFirst()) {
                    tvListeMesaji.setText("Oturuma ait kullanıcı bulunamadı.");
                    btnYeniCihaz.setEnabled(false);
                    return;
                }

                cihazSahibi = hesap.getString(0) + " " + hesap.getString(1);
                rol = hesap.getInt(2);
            }

            if (rol != 1 && rol != 2) {
                tvListeMesaji.setText("Geçersiz kullanıcı rolü.");
                btnYeniCihaz.setEnabled(false);
                return;
            }

            db.execSQL("CREATE TABLE IF NOT EXISTS cihazlar (" +
                    "cihaz_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "tc TEXT NOT NULL, " +
                    "sahibi TEXT NOT NULL, " +
                    "cihaz_turu TEXT NOT NULL, " +
                    "marka TEXT NOT NULL, " +
                    "problem TEXT NOT NULL, " +
                    "FOREIGN KEY(tc) REFERENCES kullanicilar(tc))");

            String sorgu = "SELECT cihaz_id, cihaz_turu, marka, sahibi FROM cihazlar";
            String[] parametreler = null;

            if (rol == 2) {
                sorgu += " WHERE tc = ?";
                parametreler = new String[]{tc};
            }

            sorgu += " ORDER BY cihaz_id DESC";

            try (Cursor cursor = db.rawQuery(sorgu, parametreler)) {
                while (cursor.moveToNext()) {
                    long cihazId = cursor.getLong(0);
                    String tur = cursor.getString(1);
                    String marka = cursor.getString(2);
                    String sahibi = cursor.getString(3);

                    String satir = "#" + cihazId + "  " + tur + " - " + marka;

                    if (rol == 1) {
                        satir += "\nSahibi: " + sahibi;
                    }

                    cihazSatirlari.add(satir);
                    cihazIdleri.add(cihazId);
                }
            }

            tvListeMesaji.setText("Henüz kayıtlı cihaz bulunmamaktadır.");
            lvCihazlar.setEmptyView(tvListeMesaji);
            lvCihazlar.setAdapter(new ArrayAdapter<>(
                    this, android.R.layout.simple_list_item_1, cihazSatirlari));

            lvCihazlar.setOnItemClickListener((parent, view, position, id) -> {
                Intent intent = new Intent(Cihazlar.this, CihazDetay.class);
                intent.putExtra("cihaz_id", cihazIdleri.get(position).longValue());
                startActivity(intent);
            });

            btnYeniCihaz.setOnClickListener(view -> {
                Intent intent = new Intent(Cihazlar.this, CihazKayit.class);
                intent.putExtra("tc", tc);
                intent.putExtra("cihaz_sahibi", cihazSahibi);
                startActivity(intent);
                finish();
            });

        } catch (Exception e) {
            tvListeMesaji.setText("Cihazlar getirilemedi: " + e.getMessage());
            tvListeMesaji.setVisibility(android.view.View.VISIBLE);
            btnYeniCihaz.setEnabled(false);
        }
    }
}