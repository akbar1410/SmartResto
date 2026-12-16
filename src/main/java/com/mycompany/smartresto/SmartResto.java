package com.mycompany.smartresto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartResto {

    public static void cariMenu(String nama, ArrayList<MenuResto> daftar) throws MenuTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Nama: '" + nama + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (int i = 0; i < daftar.size(); i++) {
            MenuResto item = daftar.get(i);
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

    public static void cariMenu(String kategori, boolean isKategori, ArrayList<MenuResto> daftar)
            throws MenuTidakDitemukanException {
        System.out.println("\n--------------------------------------------------");
        System.out.println(" Hasil Pencarian Kategori: '" + kategori + "'");
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (int i = 0; i < daftar.size(); i++) {
            MenuResto item = daftar.get(i);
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

    public static void cariMenu(double hargaMaksimal, ArrayList<MenuResto> daftar)
            throws MenuTidakDitemukanException {
        if (hargaMaksimal < 0) {
            throw new MenuTidakDitemukanException("Batas harga maksimal tidak boleh negatif!");
        }

        System.out.println("\n--------------------------------------------------");
        System.out.printf(" Hasil Pencarian Menu <= Rp%.0f%n", hargaMaksimal);
        System.out.println("--------------------------------------------------");
        boolean ditemukan = false;

        for (int i = 0; i < daftar.size(); i++) {
            MenuResto item = daftar.get(i);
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

    public static void simulasiProsesLayanan(MenuResto item) {
        item.penyajian();

        if (item instanceof DapatDipesan) {
            DapatDipesan itemPesan = (DapatDipesan) item;
            itemPesan.prosesPesanan();
        }

        if (item instanceof DapatDinilai) {
            DapatDinilai itemRating = (DapatDinilai) item;
            itemRating.beriRating(5);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ArrayList<MenuResto> daftarMenu = new ArrayList<>();
        HashMap<String, String> dataPelanggan = new HashMap<>();
        boolean isRunning = true;

        try {
            daftarMenu.add(new Makanan("Nasi Goreng Spesial", "Utama", 25000, true));
            daftarMenu.add(new Makanan("Ayam Bakar Madu", "Utama", 30000, false));
            daftarMenu.add(new Minuman("Es Teh Manis", "Minuman", 5000, "Large"));
            daftarMenu.add(new Minuman("Jus Alpukat", "Minuman", 15000, "Medium"));
            daftarMenu.add(new Dessert("Blueberry Cheesecake", "Dessert", 28000, true));

            dataPelanggan.put("PLG001", "Raka Pratama");
            dataPelanggan.put("PLG002", "Nadia Putri");
            dataPelanggan.put("PLG003", "Dimas Saputra");
        } catch (Exception e) {
            System.out.println("[ERROR INISIALISASI] " + e.getMessage());
        }

        while (isRunning) {
            System.out.println("\n==================================================");
            System.out.println("       SMARTRESTO RESTAURANT MANAGEMENT SYSTEM    ");
            System.out.println("==================================================");
            System.out.println(" [1] Tambah Menu Baru");
            System.out.println(" [2] Daftar Seluruh Menu & Polimorfisme");
            System.out.println(" [3] Cari Menu (Custom Exception: Nama / Kategori / Max Harga)");
            System.out.println(" [4] Filter Kategori Menu (instanceof)");
            System.out.println(" [5] Pembaruan Harga Menu");
            System.out.println(" [6] Laporan & Penjualan Resto");
            System.out.println(" [7] Kelola Pelanggan Member (HashMap)");
            System.out.println(" [8] Keluar");
            System.out.println("==================================================");
            System.out.print("Pilih Menu Opsi (1-8): ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n>>> FORM TAMBAH MENU BARU <<<");
                        System.out.println("1. Tambah Makanan");
                        System.out.println("2. Tambah Minuman");
                        System.out.println("3. Tambah Dessert");
                        System.out.print("Pilih Jenis Menu (1-3): ");
                        int jenis = scanner.nextInt();
                        scanner.nextLine();

                        if (jenis < 1 || jenis > 3) {
                            throw new Exception("Jenis menu harus bernilai 1, 2, atau 3!");
                        }

                        System.out.print("Masukkan Nama Menu      : ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Kategori Menu  : ");
                        String kategori = scanner.nextLine();
                        System.out.print("Masukkan Harga (Rp)     : ");
                        double harga = scanner.nextDouble();
                        scanner.nextLine();

                        if (jenis == 1) {
                            System.out.print("Pedas (true/false)      : ");
                            boolean pedas = scanner.nextBoolean();
                            scanner.nextLine();
                            daftarMenu.add(new Makanan(nama, kategori, harga, pedas));
                        } else if (jenis == 2) {
                            System.out.print("Ukuran (Small/Medium/Large): ");
                            String ukuran = scanner.nextLine();
                            daftarMenu.add(new Minuman(nama, kategori, harga, ukuran));
                        } else {
                            System.out.print("Manis Dingin (true/false): ");
                            boolean dingin = scanner.nextBoolean();
                            scanner.nextLine();
                            daftarMenu.add(new Dessert(nama, kategori, harga, dingin));
                        }

                        System.out.println("[+] SUKSES: Menu baru berhasil ditambahkan. (Total Menu: "
                                + daftarMenu.size() + ")");
                    }

                    case 2 -> {
                        System.out.println("\n>>> DAFTAR MENU RESTO & SIMULASI POLIMORFISME <<<");
                        if (daftarMenu.isEmpty()) {
                            System.out.println("[-] Belum ada menu yang tersimpan.");
                        } else {
                            for (int i = 0; i < daftarMenu.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarMenu.get(i).tampilkanInfo();
                                simulasiProsesLayanan(daftarMenu.get(i));
                                System.out.println();
                            }
                        }
                        System.out.println("--------------------------------------------------");
                        System.out.println("* Total Item Menu Berhasil Dibuat: " + MenuResto.totalMenuBerhasilDibuat);
                    }

                    case 3 -> {
                        System.out.println("\n>>> FITUR PENCARIAN MENU <<<");
                        System.out.println("1. Cari Berdasarkan Nama");
                        System.out.println("2. Cari Berdasarkan Kategori");
                        System.out.println("3. Cari Berdasarkan Batas Harga Maksimal");
                        System.out.print("Pilih Metode Cari (1-3): ");
                        int modeCari = scanner.nextInt();
                        scanner.nextLine();

                        try {
                            if (modeCari == 1) {
                                System.out.print("Masukkan Nama Menu: ");
                                String namaCari = scanner.nextLine();
                                cariMenu(namaCari, daftarMenu);
                            } else if (modeCari == 2) {
                                System.out.print("Masukkan Kategori Menu: ");
                                String katCari = scanner.nextLine();
                                cariMenu(katCari, true, daftarMenu);
                            } else if (modeCari == 3) {
                                System.out.print("Masukkan Batas Harga Maksimal (Rp): ");
                                double maxHarga = scanner.nextDouble();
                                scanner.nextLine();
                                cariMenu(maxHarga, daftarMenu);
                            } else {
                                System.out.println("[-] Pilihan metode cari tidak valid.");
                            }
                        } catch (MenuTidakDitemukanException e) {
                            System.out.println("[!] Peringatan Pencarian: " + e.getMessage());
                        } finally {
                            System.out.println("-> Blok finally: Proses pencarian menu telah selesai dijalankan.");
                        }
                    }

                    case 4 -> {
                        System.out.println("\n>>> FILTER KATEGORI (INSTANCEOF) <<<");
                        System.out.println("1. Khusus Makanan");
                        System.out.println("2. Khusus Minuman");
                        System.out.println("3. Khusus Dessert");
                        System.out.print("Pilih Filter (1-3): ");
                        int filter = scanner.nextInt();
                        scanner.nextLine();

                        System.out.println("\n--- Hasil Filter ---");
                        boolean ada = false;
                        for (int i = 0; i < daftarMenu.size(); i++) {
                            MenuResto item = daftarMenu.get(i);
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

                    case 5 -> {
                        System.out.println("\n>>> EDIT HARGA MENU <<<");
                        if (daftarMenu.isEmpty()) {
                            System.out.println("[-] Belum ada menu untuk diubah harganya.");
                            break;
                        }
                        for (int i = 0; i < daftarMenu.size(); i++) {
                            System.out.printf("%d. %-18s - Rp%.0f%n",
                                    (i + 1), daftarMenu.get(i).getNama(), daftarMenu.get(i).getHarga());
                        }
                        System.out.print("Pilih nomor menu: ");
                        int noMenu = scanner.nextInt();
                        scanner.nextLine();

                        if (noMenu > 0 && noMenu <= daftarMenu.size()) {
                            System.out.print("Masukkan Harga Baru (Rp): ");
                            double hargaBaru = scanner.nextDouble();
                            scanner.nextLine();

                            daftarMenu.get(noMenu - 1).setHarga(hargaBaru);
                            System.out.println("[+] SUKSES: Harga menu berhasil diperbarui.");
                        } else {
                            System.out.println("[-] Nomor menu tidak ditemukan!");
                        }
                    }

                    case 6 -> {
                        System.out.println("\n>>> LAPORAN RESTO <<<");
                        if (daftarMenu.isEmpty()) {
                            System.out.println("[-] Tidak ada data menu.");
                        } else {
                            double totalHarga = 0;
                            MenuResto termahal = daftarMenu.get(0);
                            MenuResto termurah = daftarMenu.get(0);

                            for (int i = 0; i < daftarMenu.size(); i++) {
                                MenuResto item = daftarMenu.get(i);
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
                    }

                    case 7 -> {
                        System.out.println("\n>>> KELOLA PELANGGAN MEMBER (HASHMAP) <<<");
                        System.out.println("1. Tambah Pelanggan Baru");
                        System.out.println("2. Cari Pelanggan via ID");
                        System.out.println("3. Tampilkan Semua Pelanggan");
                        System.out.print("Pilih Opsi (1-3): ");
                        int menuPelanggan = scanner.nextInt();
                        scanner.nextLine();

                        if (menuPelanggan == 1) {
                            System.out.print("Masukkan ID Pelanggan (Key) : ");
                            String id = scanner.nextLine().trim();
                            System.out.print("Masukkan Nama Pelanggan (Value): ");
                            String nama = scanner.nextLine().trim();

                            if (id.isEmpty() || nama.isEmpty()) {
                                throw new Exception("ID dan Nama pelanggan tidak boleh kosong!");
                            }

                            dataPelanggan.put(id, nama);
                            System.out.println("[+] Berhasil menyimpan data pelanggan!");
                        } else if (menuPelanggan == 2) {
                            System.out.print("Masukkan ID Pelanggan yang dicari: ");
                            String cariId = scanner.nextLine().trim();

                            if (dataPelanggan.containsKey(cariId)) {
                                System.out.println("[+] Ditemukan! Nama Pelanggan: " + dataPelanggan.get(cariId));
                            } else {
                                System.out.println("[-] Pelanggan dengan ID '" + cariId + "' tidak terdaftar.");
                            }
                        } else if (menuPelanggan == 3) {
                            System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
                            for (String keyId : dataPelanggan.keySet()) {
                                System.out.println("- ID: " + keyId + " | Nama: " + dataPelanggan.get(keyId));
                            }
                        } else {
                            System.out.println("[-] Pilihan menu pelanggan tidak valid.");
                        }
                    }

                    case 8 -> {
                        System.out.println("\n==================================================");
                        System.out.println(" TERIMA KASIH TELAH MENGGUNAKAN SMARTRESTO SYSTEM");
                        System.out.println("==================================================");
                        isRunning = false;
                    }

                    default -> System.out.println("[-] Opsi menu tidak valid (pilih 1-8).");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[!] ERROR INPUT: Masukkan harus berupa tipe data yang sesuai (misal: angka)!");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[!] ERROR: " + e.getMessage());
            } finally {
                System.out.println("-> [FINALLY] Siklus eksekusi menu selesai.");
            }
        }

        scanner.close();
    }
}