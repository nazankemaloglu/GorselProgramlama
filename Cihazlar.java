package com.example.servistakip;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Cihazlar extends AppCompatActivity {

    SQLiteDatabase servisDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cihazlar);

        TextView tvCihazListesi =
                findViewById(R.id.tv_cihaz_listesi);

        Button btnYeniCihaz =
                findViewById(R.id.btn_yeni_cihaz);

        String tc = getIntent().getStringExtra("tc");

        String cihazSahibi =
                getIntent().getStringExtra("cihaz_sahibi");

        if (tc == null) {

            Toast.makeText(
                    Cihazlar.this,
                    "Kullanıcı bilgisi alınamadı.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        servisDatabase = openOrCreateDatabase(
                "servis_veritabani.db",
                MODE_PRIVATE,
                null
        );

        try {

            Cursor cursor = servisDatabase.rawQuery(
                    "SELECT cihaz_id, tc, sahibi, " +
                            "cihaz_turu, marka, problem " +
                            "FROM cihazlar " +
                            "WHERE tc = ? " +
                            "ORDER BY cihaz_id DESC",
                    new String[]{tc}
            );

            StringBuilder liste =
                    new StringBuilder();

            while (cursor.moveToNext()) {

                int cihazId = cursor.getInt(0);
                String cihazTC = cursor.getString(1);
                String sahibi = cursor.getString(2);
                String cihazTuru = cursor.getString(3);
                String marka = cursor.getString(4);
                String problem = cursor.getString(5);

                liste.append("Cihaz numarası: ")
                        .append(cihazId)
                        .append("\n");

                liste.append("T.C.: ")
                        .append(cihazTC)
                        .append("\n");

                liste.append("Cihaz sahibi: ")
                        .append(sahibi)
                        .append("\n");

                liste.append("Cihaz türü: ")
                        .append(cihazTuru)
                        .append("\n");

                liste.append("Marka: ")
                        .append(marka)
                        .append("\n");

                liste.append("Problem: ")
                        .append(problem)
                        .append("\n");

                liste.append(
                        "--------------------------------\n\n"
                );
            }

            cursor.close();

            if (liste.length() == 0) {

                tvCihazListesi.setText(
                        "Henüz kayıtlı cihaz bulunmamaktadır."
                );

            } else {

                tvCihazListesi.setText(
                        liste.toString()
                );
            }

        } catch (Exception e) {

            tvCihazListesi.setText(
                    "Cihazlar getirilemedi: " +
                            e.getMessage()
            );
        }

        btnYeniCihaz.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        Intent intent = new Intent(
                                Cihazlar.this,
                                CihazKayit.class
                        );

                        intent.putExtra("tc", tc);
                        intent.putExtra(
                                "cihaz_sahibi",
                                cihazSahibi
                        );

                        startActivity(intent);
                        finish();
                    }
                }
        );
    }
}