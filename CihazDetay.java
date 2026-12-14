package com.example.servistakip;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CihazDetay extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cihaz_detay);

        TextView tvCihazDetay = findViewById(R.id.tv_cihaz_detay);
        TextView tvDurum = findViewById(R.id.tv_durum);
        Spinner spDurum = findViewById(R.id.sp_durum);
        Button btnDurumKaydet = findViewById(R.id.btn_durum_kaydet);
        Button btnListeyeDon = findViewById(R.id.btn_listeye_don);

        // Yeni bir liste ekranı açmadan önceki ekrana döner.
        btnListeyeDon.setOnClickListener(v -> finish());

        // 1. Oturumdaki T.C. ve listeden gönderilen cihaz numarası
        SharedPreferences oturum =
                getSharedPreferences("servis_oturum", MODE_PRIVATE);

        String tc = oturum.getString("tc", "");
        long cihazId = getIntent().getLongExtra("cihaz_id", -1);

        if (tc.isEmpty() || cihazId <= 0) {
            Toast.makeText(this, "Oturum veya cihaz bilgisi alınamadı.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int rol;
        String mevcutDurum;

        try (SQLiteDatabase db = openOrCreateDatabase(
                "servis_veritabani.db", MODE_PRIVATE, null)) {

            // 2. Giriş yapan kişinin rolünü veritabanından al.
            try (Cursor kullanici = db.rawQuery(
                    "SELECT rol FROM kullanicilar WHERE tc = ?",
                    new String[]{tc})) {

                if (!kullanici.moveToFirst()) {
                    Toast.makeText(this, "Oturumdaki kullanıcı bulunamadı.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                rol = kullanici.getInt(0);
            }

            if (rol != 1 && rol != 2) {
                Toast.makeText(this, "Geçersiz kullanıcı rolü.",
                        Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // 3. Eski veritabanında durum sütunu yoksa ekle.
            boolean durumSutunuVar = false;

            try (Cursor sutunlar = db.rawQuery(
                    "PRAGMA table_info(cihazlar)", null)) {

                int adSutunu = sutunlar.getColumnIndexOrThrow("name");

                while (sutunlar.moveToNext()) {
                    if ("durum".equals(sutunlar.getString(adSutunu))) {
                        durumSutunuVar = true;
                        break;
                    }
                }
            }

            if (!durumSutunuVar) {
                db.execSQL("ALTER TABLE cihazlar ADD COLUMN " +
                        "durum TEXT NOT NULL DEFAULT 'Yeni Geldi'");
            }

            // 4. Yönetici herhangi bir kaydı, kullanıcı yalnızca kendisininkini açar.
            String sorgu = "SELECT sahibi, cihaz_turu, marka, problem, durum " +
                    "FROM cihazlar WHERE cihaz_id = ?";

            String[] parametreler;

            if (rol == 1) {
                parametreler = new String[]{String.valueOf(cihazId)};
            } else {
                sorgu = sorgu + " AND tc = ?";
                parametreler = new String[]{String.valueOf(cihazId), tc};
            }

            try (Cursor cihaz = db.rawQuery(sorgu, parametreler)) {

                if (!cihaz.moveToFirst()) {
                    Toast.makeText(this, "Cihaz bulunamadı veya erişim izniniz yok.",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                tvCihazDetay.setText(
                        "Cihaz numarası: " + cihazId + "\n\n" +
                                "Cihaz sahibi: " + cihaz.getString(0) + "\n" +
                                "Cihaz türü: " + cihaz.getString(1) + "\n" +
                                "Marka: " + cihaz.getString(2) + "\n\n" +
                                "Problem:\n" + cihaz.getString(3)
                );

                mevcutDurum = cihaz.getString(4);
                tvDurum.setText("Durum: " + mevcutDurum);
            }

        } catch (Exception e) {
            Log.e("CihazDetay", "Cihaz okunamadı", e);
            Toast.makeText(this, "Cihaz bilgileri getirilemedi.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 5. Normal kullanıcı durumu okur; düzenleme alanları gizli kalır.
        if (rol != 1) {
            return;
        }

        spDurum.setVisibility(View.VISIBLE);
        btnDurumKaydet.setVisibility(View.VISIBLE);

        String[] durumlar = {"Yeni Geldi", "İşlemde", "Tamamlandı"};

        ArrayAdapter<String> durumAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, durumlar);

        durumAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spDurum.setAdapter(durumAdapter);

        // Açılır listede veritabanındaki mevcut durum seçili gelsin.
        int seciliSira = durumAdapter.getPosition(mevcutDurum);
        if (seciliSira >= 0) {
            spDurum.setSelection(seciliSira);
        }

        // 6. Sadece bu cihazı güncelle; sorgu yönetici rolünü tekrar kontrol eder.
        btnDurumKaydet.setOnClickListener(v -> {
            String yeniDurum = spDurum.getSelectedItem().toString();

            try (SQLiteDatabase db = openOrCreateDatabase(
                    "servis_veritabani.db", MODE_PRIVATE, null);
                 SQLiteStatement sorguGuncelle = db.compileStatement(
                         "UPDATE cihazlar SET durum = ? " +
                                 "WHERE cihaz_id = ? AND EXISTS (" +
                                 "SELECT 1 FROM kullanicilar WHERE tc = ? AND rol = 1)")) {

                sorguGuncelle.bindString(1, yeniDurum);
                sorguGuncelle.bindLong(2, cihazId);
                sorguGuncelle.bindString(3, tc);

                int guncellenenSatir = sorguGuncelle.executeUpdateDelete();

                if (guncellenenSatir == 1) {
                    tvDurum.setText("Durum: " + yeniDurum);
                    Toast.makeText(this, "Cihaz durumu güncellendi.",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Cihaz bulunamadı veya güncelleme izniniz yok.",
                            Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {
                Log.e("CihazDetay", "Durum güncellenemedi", e);
                Toast.makeText(this, "Cihaz durumu kaydedilemedi.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}