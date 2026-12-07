package com.sunucu.hatakontrol;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class AnaSinif extends JavaPlugin {

    @Override
    public void onEnable() {
        // Sunucu açıldıktan 4 saniye sonra logları tara
        Bukkit.getScheduler().runTaskLater(this, this::loglariAyikla, 80L);
    }

    private void loglariAyikla() {
        File klasor = new File(getDataFolder(), "GercekSunucuHatalari");
        if (!klasor.exists()) klasor.mkdirs();

        String tarih = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        File logDosyasi = new File("logs/latest.log");
        File txtRaporu = new File(klasor, "Kritik_Hatalar_" + tarih + ".txt");

        StringBuilder rapor = new StringBuilder("=== KRITIK HATA RAPORU ===\n\n");
        int sayac = 0;

        if (logDosyasi.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(logDosyasi))) {
                String satir;
                while ((satir = reader.readLine()) != null) {
                    if (satir.contains("ERROR") || satir.contains("Exception") || satir.contains("Severe")) {
                        rapor.append(satir).append("\n");
                        sayac++;
                        if (sayac >= 100) break; // En fazla 100 hata satırı yazar
                    }
                }
                if (sayac == 0) rapor.append("Temiz! Hiçbir hata bulunamadı.");
            } catch (IOException e) {
                rapor.append("Okuma hatası: ").append(e.getMessage());
            }
        } else {
            rapor.append("Log dosyası bulunamadı.");
        }

        try (FileWriter writer = new FileWriter(txtRaporu)) {
            writer.write(rapor.toString());
            getLogger().info(">>> Kritik hatalar kısa ve öz şekilde .txt dosyasına yazıldı!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
