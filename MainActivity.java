package com.example.servistakip;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    SQLiteDatabase servisDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etGirisTC =
                findViewById(R.id.et_kadi);

        EditText etGirisSifre =
                findViewById(R.id.et_sifre);

        Button btnGirisYap =
                findViewById(R.id.btn_Giris);

        Button btnKayitOl =
                findViewById(R.id.btn_KayitOl);

        servisDatabase = openOrCreateDatabase(
                "servis_veritabani.db",
                MODE_PRIVATE,
                null
        );

        /*
         * Kayıt ol sayfasına geçiş
         */
        btnKayitOl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(
                        MainActivity.this,
                        KayitOl.class
                );

                startActivity(intent);
            }
        });

        /*
         * Giriş yap butonu
         */
        btnGirisYap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String tc = etGirisTC
                        .getText()
                        .toString()
                        .trim();

                String sifre = etGirisSifre
                        .getText()
                        .toString();

                if (tc.isEmpty() || sifre.isEmpty()) {

                    Toast.makeText(
                            MainActivity.this,
                            "T.C. ve şifre alanlarını doldurunuz.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                if (!tc.matches("\\d{11}")) {

                    Toast.makeText(
                            MainActivity.this,
                            "T.C. kimlik numarası 11 rakam olmalıdır.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                try {

                    Cursor cursor = servisDatabase.rawQuery(
                            "SELECT ad, soyad, rol " +
                                    "FROM kullanicilar " +
                                    "WHERE tc = ? AND sifre = ?",
                            new String[]{tc, sifre}
                    );

                    if (cursor.moveToFirst()) {

                        String ad = cursor.getString(0);
                        String soyad = cursor.getString(1);
                        int rol = cursor.getInt(2);

                        String cihazSahibi = ad + " " + soyad;

                        cursor.close();

                        if (rol == 1) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Giriş başarılı.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    CihazKayit.class
                            );

                            intent.putExtra("tc", tc);
                            intent.putExtra(
                                    "cihaz_sahibi",
                                    cihazSahibi
                            );

                            startActivity(intent);

                        } else if (rol == 2) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Kullanıcı sayfası daha sonra eklenecek.",
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Geçersiz kullanıcı rolü.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } else {

                        cursor.close();

                        Toast.makeText(
                                MainActivity.this,
                                "T.C. veya şifre hatalı.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } catch (Exception e) {

                    Toast.makeText(
                            MainActivity.this,
                            "Giriş hatası: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }
}