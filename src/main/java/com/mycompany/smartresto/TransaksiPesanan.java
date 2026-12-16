package com.mycompany.smartresto;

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
    }
}