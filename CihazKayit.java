package com.example.servistakip;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CihazKayit extends AppCompatActivity {

    SQLiteDatabase servisDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cihaz_kayit);

        EditText etCihazTC =findViewById(R.id.et_cihaz_tc);

        TextView tvCihazSahibi =findViewById(R.id.tv_cihaz_sahibi);

        Spinner spCihazTuru =findViewById(R.id.sp_cihaz_turu);

        Spinner spMarka =findViewById(R.id.sp_marka);

        EditText etCihazProblemi =findViewById(R.id.et_cihaz_problemi);

        Button btnCihazKaydet =findViewById(R.id.btn_cihaz_kaydet);

        /*
         * MainActivity tarafından gönderilen bilgiler
         */
        String tc = getIntent().getStringExtra("tc");

        String cihazSahibi =
                getIntent().getStringExtra("cihaz_sahibi");

        if (tc == null || cihazSahibi == null) {

            Toast.makeText(
                    CihazKayit.this,
                    "Kullanıcı bilgileri alınamadı.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        /*
         * Kullanıcı TC'yi değiştiremesin.
         */
        etCihazTC.setText(tc);
        etCihazTC.setEnabled(false);

        tvCihazSahibi.setText(
                "Cihaz sahibi: " + cihazSahibi
        );

        servisDatabase = openOrCreateDatabase(
                "servis_veritabani.db",
                MODE_PRIVATE,
                null
        );

        servisDatabase.execSQL(
                "PRAGMA foreign_keys = ON"
        );

        /*
         * Cihazlar tablosunu oluşturur.
         */
        servisDatabase.execSQL(
                "CREATE TABLE IF NOT EXISTS cihazlar (" +
                        "cihaz_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tc TEXT NOT NULL, " +
                        "sahibi TEXT NOT NULL, " +
                        "cihaz_turu TEXT NOT NULL, " +
                        "marka TEXT NOT NULL, " +
                        "problem TEXT NOT NULL, " +
                        "FOREIGN KEY(tc) REFERENCES kullanicilar(tc))"
        );

        btnCihazKaydet.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        String cihazTuru =
                                spCihazTuru
                                        .getSelectedItem()
                                        .toString();

                        String marka =
                                spMarka
                                        .getSelectedItem()
                                        .toString();

                        String problem =
                                etCihazProblemi
                                        .getText()
                                        .toString()
                                        .trim();

                        if (problem.isEmpty()) {

                            Toast.makeText(
                                    CihazKayit.this,
                                    "Cihaz problemini yazınız.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        try {

                            ContentValues degerler =
                                    new ContentValues();

                            degerler.put("tc", tc);
                            degerler.put(
                                    "sahibi",
                                    cihazSahibi
                            );
                            degerler.put(
                                    "cihaz_turu",
                                    cihazTuru
                            );
                            degerler.put(
                                    "marka",
                                    marka
                            );
                            degerler.put(
                                    "problem",
                                    problem
                            );

                            long sonuc =
                                    servisDatabase.insert(
                                            "cihazlar",
                                            null,
                                            degerler
                                    );

                            if (sonuc == -1) {

                                Toast.makeText(
                                        CihazKayit.this,
                                        "Cihaz kaydedilemedi.",
                                        Toast.LENGTH_LONG
                                ).show();

                            } else {

                                Toast.makeText(
                                        CihazKayit.this,
                                        "Cihaz başarıyla kaydedildi.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(
                                        CihazKayit.this,
                                        Cihazlar.class
                                );

                                intent.putExtra("tc", tc);
                                intent.putExtra(
                                        "cihaz_sahibi",
                                        cihazSahibi
                                );

                                startActivity(intent);
                                finish();
                            }

                        } catch (Exception e) {

                            Toast.makeText(
                                    CihazKayit.this,
                                    "Kayıt hatası: " +
                                            e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }
}