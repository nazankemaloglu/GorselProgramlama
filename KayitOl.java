package com.example.servistakip;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class KayitOl extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kayit_ol);

        Button btnKayitOl = findViewById(R.id.btn_kkayitOl);

        EditText etTC = findViewById(R.id.et_tc);
        EditText etAd = findViewById(R.id.et_ad);
        EditText etSoyad = findViewById(R.id.et_soyad);
        EditText etSifre = findViewById(R.id.et_ksifre);
        EditText etTelefon = findViewById(R.id.et_telefon);

        SQLiteDatabase servisDatabase =
                openOrCreateDatabase(
                        "servis_veritabani.db",
                        MODE_PRIVATE,
                        null
                );

        servisDatabase.execSQL(
                "CREATE TABLE IF NOT EXISTS kullanicilar (" +
                        "tc TEXT PRIMARY KEY, " +
                        "ad TEXT NOT NULL, " +
                        "soyad TEXT NOT NULL, " +
                        "sifre TEXT NOT NULL, " +
                        "telefon TEXT NOT NULL, " +
                        "rol INTEGER NOT NULL)"
        );

        btnKayitOl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String tc = etTC.getText().toString().trim();
                String ad = etAd.getText().toString().trim();
                String soyad = etSoyad.getText().toString().trim();
                String sifre = etSifre.getText().toString();
                String telefon = etTelefon.getText().toString().trim();

                int rol = 1;

                // Önce boş alan kontrolü
                if (tc.isEmpty() ||
                        ad.isEmpty() ||
                        soyad.isEmpty() ||
                        sifre.isEmpty() ||
                        telefon.isEmpty()) {

                    Toast.makeText(
                            KayitOl.this,
                            "Lütfen bütün alanları doldurunuz.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                // T.C. 11 rakamdan oluşmalı
                if (!tc.matches("\\d{11}")) {

                    Toast.makeText(
                            KayitOl.this,
                            "T.C. kimlik numarası 11 rakam olmalıdır.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                try {

                    ContentValues degerler = new ContentValues();

                    degerler.put("tc", tc);
                    degerler.put("ad", ad);
                    degerler.put("soyad", soyad);
                    degerler.put("sifre", sifre);
                    degerler.put("telefon", telefon);
                    degerler.put("rol", rol);

                    long sonuc = servisDatabase.insert(
                            "kullanicilar",
                            null,
                            degerler
                    );

                    if (sonuc == -1) {

                        Toast.makeText(
                                KayitOl.this,
                                "Kayıt yapılamadı. Bu T.C. daha önce kaydedilmiş olabilir.",
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                KayitOl.this,
                                "Kullanıcı başarıyla kaydedildi.",
                                Toast.LENGTH_SHORT
                        ).show();

                        etTC.setText("");
                        etAd.setText("");
                        etSoyad.setText("");
                        etSifre.setText("");
                        etTelefon.setText("");

                        etTC.requestFocus();

                        Intent i = new Intent(
                                KayitOl.this,
                                MainActivity.class
                        );

                        startActivity(i);
                    }

                } catch (Exception e) {

                    Toast.makeText(
                            KayitOl.this,
                            "Kayıt hatası: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }
}