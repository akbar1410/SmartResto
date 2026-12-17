package com.mycompany.smartresto.test;

import com.mycompany.smartresto.model.MenuResto;
import com.mycompany.smartresto.model.Minuman;
import com.mycompany.smartresto.model.Pelanggan;
import com.mycompany.smartresto.model.Restoran;
import java.io.File;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SMARTRESTO ===");

        try {
            Pelanggan p1 = new Pelanggan("PLG-10", "Vidia Zahra Atikah");
            assert "Vidia Zahra Atikah".equals(p1.getNama()) : "Nama pelanggan tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek Pelanggan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        try {
            new Pelanggan("", "Nama Kosong");
            System.out.println("[FAIL] TC-02: Seharusnya menolak ID kosong.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: ID Pelanggan kosong ditolak.");
        }

        try {
            Restoran r = new Restoran("Uji Enkapsulasi", "test_resto.dat", "test_log.txt");
            r.tambahMenu(new Minuman("Es Kelapa Muda", "Minuman Segar", 15000, "Dingin"));
            assert r.getJumlahMenu() == 1 : "Jumlah menu seharusnya 1";
            List<MenuResto> readOnly = r.getDaftarMenu();
            readOnly.clear();
            System.out.println("[FAIL] TC-03: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-03: Enkapsulasi unmodifiableList & getJumlahMenu valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-03: " + e.getMessage());
        }

        try {
            Restoran r = new Restoran("Uji Duplikasi", "test_resto.dat", "test_log.txt");
            r.tambahPelanggan(new Pelanggan("PLG-01", "Akbar Rido Novanda"));
            r.tambahPelanggan(new Pelanggan("PLG-01", "Duplikat"));
            System.out.println("[FAIL] TC-04: Seharusnya menolak duplikasi ID Pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-04: Duplikasi ID Pelanggan ditolak di Model.");
        }

        String dbUji = "test_smartresto.dat";
        String logUji = "test_log_resto.txt";
        try {
            Restoran rSimpan = new Restoran("Uji I/O", dbUji, logUji);
            rSimpan.tambahMenu(new Minuman("Es Kelapa Muda", "Minuman Segar", 15000, "Dingin"));
            rSimpan.tambahPelanggan(new Pelanggan("PLG-01", "Akbar Rido Novanda"));
            rSimpan.prosesPesanan("PLG-01", 0, 2, "QRIS");
            rSimpan.simpanDataKeFile();

            Restoran rMuat = new Restoran("Uji I/O", dbUji, logUji);
            rMuat.muatDataDariFile();
            assert rMuat.getJumlahMenu() == 1 : "Menu gagal dimuat";
            assert rMuat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert rMuat.bacaLogTransaksiTeks().contains("QRIS") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-05: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        } finally {
            new File(dbUji).delete();
            new File(logUji).delete();
        }
    }
}
