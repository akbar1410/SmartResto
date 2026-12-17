package com.mycompany.smartresto.model;

import com.mycompany.smartresto.model.DapatDinilai;
import com.mycompany.smartresto.model.DapatDipesan;
import com.mycompany.smartresto.model.Pelanggan;
import com.mycompany.smartresto.model.MenuResto;
import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPesanan {
    public static void prosesPesananMenu(Pelanggan pelanggan, MenuResto menu) {
        System.out.println("\n===== STRUK TRANSAKSI SMARTRESTO =====");
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ")");
        System.out.println("Menu      : " + menu.getNama() + " (" + menu.getKategori() + ")");
        System.out.printf("Harga     : Rp%.0f%n", menu.getHarga());
        System.out.println("Status    : Berhasil dicatat di sistem.");

        menu.penyajian();

        if (menu instanceof DapatDipesan) {
            ((DapatDipesan) menu).prosesPesanan();
        }
        if (menu instanceof DapatDinilai) {
            ((DapatDinilai) menu).beriRating(5);
        }
        System.out.println("======================================");

        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi_resto.txt", true);
            String log = String.format("Pelanggan: %s (%s) | Menu: %s | Harga: Rp%.0f%n",
                    pelanggan.getNama(), pelanggan.getIdPelanggan(), menu.getNama(), menu.getHarga());
            pipaTulis.write(log);
            pipaTulis.close();
            System.out.println("-> [FILE I/O] Riwayat transaksi dicatat ke log_transaksi_resto.txt.");
        } catch (IOException e) {
            System.out.println("[!] Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }
}