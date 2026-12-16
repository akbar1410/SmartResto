package com.mycompany.smartresto;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Restoran {
    private String namaResto;
    private DapurUtama dapurUtama;
    private ArrayList<MenuResto> daftarMenu;
    private HashMap<String, Pelanggan> dataPelanggan;

    public Restoran(String namaResto) {
        this.namaResto = namaResto;
        this.dapurUtama = new DapurUtama("Dapur Utama SmartResto", 12);
        this.daftarMenu = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaRestoran() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaResto + " ***");
        dapurUtama.bukaDapur();
    }

    public void tambahMenu(MenuResto m) {
        daftarMenu.add(m);
        System.out.println("[+] SUKSES: Menu baru berhasil ditambahkan. (Total Menu: " + daftarMenu.size() + ")");
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("[+] Berhasil menambahkan pelanggan!");
    }

    public void lihatSemuaMenu() {
        if (daftarMenu.isEmpty()) {
            System.out.println("[-] Belum ada menu yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarMenu.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarMenu.get(i).tampilkanInfo();
            simulasiProsesLayanan(daftarMenu.get(i));
            System.out.println();
        }
        System.out.println("--------------------------------------------------");
        System.out.println("* Total Item Menu Berhasil Dibuat: " + MenuResto.totalMenuBerhasilDibuat);
    }

    public void simulasiProsesLayanan(MenuResto item) {
        item.penyajian();
        if (item instanceof DapatDipesan) {
            ((DapatDipesan) item).prosesPesanan();
        }
        if (item instanceof DapatDinilai) {
            ((DapatDinilai) item).beriRating(5);
        }
    }

    public void cariMenu(String nama) throws MenuTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Nama: '" + nama + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (MenuResto item : daftarMenu) {
            if (item.getNama().equalsIgnoreCase(nama)) {
                System.out.print(">> ");
                item.tampilkanInfo();
                simulasiProsesLayanan(item);
                ditemukan = true;
            }
        }

        if (!ditemukan) {
            throw new MenuTidakDitemukanException("Menu dengan nama '" + nama + "' tidak ditemukan di daftar menu.");
        }
    }

    public void cariMenu(String kategori, boolean isKategori) throws MenuTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Kategori: '" + kategori + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (MenuResto item : daftarMenu) {
            if (item.getKategori().equalsIgnoreCase(kategori)) {
                System.out.print(">> ");
                item.tampilkanInfo();
                simulasiProsesLayanan(item);
                ditemukan = true;
            }
        }

        if (!ditemukan) {
            throw new MenuTidakDitemukanException("Menu pada kategori '" + kategori + "' tidak ditemukan.");
        }
    }

    public void cariMenu(double hargaMaksimal) throws MenuTidakDitemukanException {
        if (hargaMaksimal < 0) {
            throw new MenuTidakDitemukanException("Batas harga maksimal tidak boleh negatif!");
        }

        System.out.println("\n--------------------------------------------------");
        System.out.printf(" Hasil Pencarian Menu <= Rp%.0f%n", hargaMaksimal);
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (MenuResto item : daftarMenu) {
            if (item.getHarga() <= hargaMaksimal) {
                System.out.print(">> ");
                item.tampilkanInfo();
                ditemukan = true;
            }
        }

        if (!ditemukan) {
            throw new MenuTidakDitemukanException(
                    String.format("Tidak ada menu dengan harga <= Rp%.0f.", hargaMaksimal));
        }
    }

    public void filterKategori(int filter) {
        System.out.println("\n--- Hasil Filter ---");
        boolean ada = false;
        for (MenuResto item : daftarMenu) {
            if (filter == 1 && item instanceof Makanan) {
                item.tampilkanInfo();
                ada = true;
            } else if (filter == 2 && item instanceof Minuman) {
                item.tampilkanInfo();
                ada = true;
            } else if (filter == 3 && item instanceof Dessert) {
                item.tampilkanInfo();
                ada = true;
            }
        }
        if (!ada) {
            System.out.println("[-] Menu dalam jenis ini tidak ditemukan.");
        }
    }

    public void tampilkanDaftarHarga() {
        for (int i = 0; i < daftarMenu.size(); i++) {
            System.out.printf("%d. %-18s - Rp%.0f%n",
                    (i + 1), daftarMenu.get(i).getNama(), daftarMenu.get(i).getHarga());
        }
    }

    public void perbaruiHargaMenu(int index, double hargaBaru) throws Exception {
        if (index >= 0 && index < daftarMenu.size()) {
            daftarMenu.get(index).setHarga(hargaBaru);
            System.out.println("[+] SUKSES: Harga menu berhasil diperbarui.");
        } else {
            System.out.println("[-] Nomor menu tidak ditemukan!");
        }
    }

    public void tampilkanLaporan() {
        if (daftarMenu.isEmpty()) {
            System.out.println("[-] Tidak ada data menu.");
            return;
        }
        double totalHarga = 0;
        MenuResto termahal = daftarMenu.get(0);
        MenuResto termurah = daftarMenu.get(0);

        for (MenuResto item : daftarMenu) {
            double harga = item.getHarga();
            totalHarga += harga;
            if (harga > termahal.getHarga()) termahal = item;
            if (harga < termurah.getHarga()) termurah = item;
        }

        System.out.println("--------------------------------------------------");
        System.out.printf(" Total Menu Tersimpan    : %d Item%n", daftarMenu.size());
        System.out.printf(" Total Harga Seluruh Menu: Rp%.0f%n", totalHarga);
        System.out.printf(" Rata-rata Harga Menu    : Rp%.0f%n", (totalHarga / daftarMenu.size()));
        System.out.println("--------------------------------------------------");
        System.out.printf(" [+] Menu Termahal : %s (Rp%.0f)%n", termahal.getNama(), termahal.getHarga());
        System.out.printf(" [+] Menu Termurah : %s (Rp%.0f)%n", termurah.getNama(), termurah.getHarga());
        System.out.println("--------------------------------------------------");
    }

    public void cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            System.out.println("[+] Ditemukan! Nama Pelanggan: " + dataPelanggan.get(id).getNama());
        } else {
            System.out.println("[-] Pelanggan dengan ID '" + id + "' tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_smartresto.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarMenu);
            mesinPembeku.writeObject(this.dataPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SERIALIZATION] Seluruh data menu dan pelanggan berhasil disimpan ke data_smartresto.dat.");
        } catch (Exception e) {
            System.out.println("[!] Gagal menyimpan data objek: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_smartresto.dat");
            if (!cekFile.exists()) {
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarMenu = (ArrayList<MenuResto>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            MenuResto.totalMenuBerhasilDibuat = this.daftarMenu.size();

            mesinPembangkit.close();
            System.out.println("-> [DESERIALIZATION] Data berhasil dimuat ulang dari data_smartresto.dat.");
        } catch (Exception e) {
            System.out.println("[!] Gagal memuat data objek: " + e.getMessage());
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi SmartResto ---");
        try {
            File fileLog = new File("log_transaksi_resto.txt");
            if (!fileLog.exists()) {
                System.out.println("[-] Belum ada file log transaksi.");
                return;
            }

            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("[!] Gagal membuka file log transaksi.");
        }
    }

    public Pelanggan getPelanggan(String id) {
        return dataPelanggan.get(id);
    }

    public MenuResto getMenuInt(int index) {
        return daftarMenu.get(index);
    }

    public int getJumlahMenu() {
        return daftarMenu.size();
    }
}