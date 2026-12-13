package com.benzin.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** SQL Server bağlantısını açan basit yardımcı sınıf. */
public final class VeritabaniBaglantisi {
    private static final String BAGLANTI_ADRESI =
            "jdbc:sqlserver://127.0.0.1:1433;databaseName=YakitIstasyonu;encrypt=true;trustServerCertificate=true;integratedSecurity=true";
    private static final Path WINDOWS_KIMLIK_DOSYASI = Path.of(
            "target", "native", "mssql-jdbc_auth-13.6.3.x64.dll");
    private static boolean kimlikDosyasiYuklendi;

    private VeritabaniBaglantisi() { }

    /** Windows hesabı ile SQL Server'a bağlanır. */
    public static synchronized Connection baglan() throws SQLException {
        windowsKimlikDosyasiniYukle();
        return DriverManager.getConnection(BAGLANTI_ADRESI);
    }

    private static void windowsKimlikDosyasiniYukle() throws SQLException {
        if (kimlikDosyasiYuklendi) return;
        if (!System.getProperty("os.name").toLowerCase().contains("windows")) {
            throw new SQLException("Bu proje Windows SQL Server bağlantısı için ayarlandı.");
        }
        if (!Files.exists(WINDOWS_KIMLIK_DOSYASI)) {
            throw new SQLException("SQL Server bağlantı dosyası bulunamadı. IntelliJ'de Maven > Reload Project yapıp projeyi derle.");
        }
        try {
            System.load(WINDOWS_KIMLIK_DOSYASI.toAbsolutePath().toString());
            kimlikDosyasiYuklendi = true;
        } catch (UnsatisfiedLinkError hata) {
            throw new SQLException("Windows SQL Server kimlik doğrulama dosyası yüklenemedi: " + hata.getMessage(), hata);
        }
    }
}
