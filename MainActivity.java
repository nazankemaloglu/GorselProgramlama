package com.example.servistakip;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText etGirisTC = findViewById(R.id.et_kadi);
        EditText etGirisSifre = findViewById(R.id.et_sifre);
        Button btnGirisYap = findViewById(R.id.btn_Giris);
        Button btnKayitOl = findViewById(R.id.btn_KayitOl);

        btnKayitOl.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, KayitOl.class);
            startActivity(intent);
        });

        btnGirisYap.setOnClickListener(view -> {
            String tc = etGirisTC.getText().toString().trim();
            String sifre = etGirisSifre.getText().toString();

            if (tc.isEmpty() || sifre.isEmpty()) {
                Toast.makeText(this, "T.C. ve şifre alanlarını doldurunuz.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!tc.matches("[0-9]{11}")) {
                Toast.makeText(this, "T.C. kimlik numarası 11 rakam olmalıdır.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            try (SQLiteDatabase db = openOrCreateDatabase(
                    "servis_veritabani.db", MODE_PRIVATE, null)) {

                // İlk kurulumda henüz kayıt ekranı açılmamış olabilir.
                db.execSQL("CREATE TABLE IF NOT EXISTS kullanicilar (" +
                        "tc TEXT PRIMARY KEY, " +
                        "ad TEXT NOT NULL, " +
                        "soyad TEXT NOT NULL, " +
                        "sifre TEXT NOT NULL, " +
                        "telefon TEXT NOT NULL, " +
                        "rol INTEGER NOT NULL)");

                int rol;

                try (Cursor cursor = db.rawQuery(
                        "SELECT rol FROM kullanicilar WHERE tc = ? AND sifre = ?",
                        new String[]{tc, sifre})) {

                    if (!cursor.moveToFirst()) {
                        Toast.makeText(this, "T.C. veya şifre hatalı.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    rol = cursor.getInt(0);
                }

                if (rol != 1 && rol != 2) {
                    Toast.makeText(this, "Geçersiz kullanıcı rolü.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                getSharedPreferences("servis_oturum", MODE_PRIVATE)
                        .edit()
                        .putString("tc", tc)
                        .apply();

                Intent intent = new Intent(MainActivity.this, Cihazlar.class);
                startActivity(intent);

            } catch (Exception e) {
                Toast.makeText(this, "Giriş hatası: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}