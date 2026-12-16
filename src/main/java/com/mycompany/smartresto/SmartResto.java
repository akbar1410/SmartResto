package com.mycompany.smartresto;

import java.io.File;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartResto {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Restoran smartResto = new Restoran("SmartResto Nusantara");
        smartResto.bukaRestoran();

        boolean isRunning = true;
        File fileData = new File("data_smartresto.dat");

        if (fileData.exists()) {
            smartResto.muatDataDariFile();
        } else {
            try {
                smartResto.tambahMenu(new Makanan("Nasi Goreng Spesial", "Utama", 25000, true));
                smartResto.tambahMenu(new Makanan("Ayam Bakar Madu", "Utama", 30000, false));
                smartResto.tambahMenu(new Minuman("Es Teh Manis", "Minuman", 5000, "Large"));
                smartResto.tambahMenu(new Minuman("Jus Alpukat", "Minuman", 15000, "Medium"));
                smartResto.tambahMenu(new Dessert("Blueberry Cheesecake", "Dessert", 28000, true));

                smartResto.tambahPelanggan(new Pelanggan("PLG001", "Raka Pratama"));
                smartResto.tambahPelanggan(new Pelanggan("PLG002", "Nadia Putri"));
                smartResto.tambahPelanggan(new Pelanggan("PLG003", "Dimas Saputra"));
            } catch (Exception e) {
                System.out.println("[ERROR INISIALISASI] " + e.getMessage());
            }
        }

        while (isRunning) {
            System.out.println("\n==================================================");
            System.out.println("       SMARTRESTO RESTAURANT MANAGEMENT SYSTEM    ");
            System.out.println("==================================================");
            System.out.println(" [1] Tambah Menu Baru");
            System.out.println(" [2] Daftar Seluruh Menu & Polimorfisme");
            System.out.println(" [3] Cari Menu (Nama / Kategori / Max Harga)");
            System.out.println(" [4] Filter Kategori Menu (instanceof)");
            System.out.println(" [5] Pembaruan Harga Menu");
            System.out.println(" [6] Laporan & Penjualan Resto");
            System.out.println(" [7] Kelola Pelanggan Member (Aggregation)");
            System.out.println(" [8] Pemesanan Menu Pelanggan (Association & Log)");
            System.out.println(" [9] Baca File Log Transaksi (File I/O)");
            System.out.println(" [10] Simpan & Keluar (Serialization)");
            System.out.println("==================================================");
            System.out.print("Pilih Menu Opsi (1-10): ");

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
                            smartResto.tambahMenu(new Makanan(nama, kategori, harga, pedas));
                        } else if (jenis == 2) {
                            System.out.print("Ukuran (Small/Medium/Large): ");
                            String ukuran = scanner.nextLine();
                            smartResto.tambahMenu(new Minuman(nama, kategori, harga, ukuran));
                        } else {
                            System.out.print("Manis Dingin (true/false): ");
                            boolean dingin = scanner.nextBoolean();
                            scanner.nextLine();
                            smartResto.tambahMenu(new Dessert(nama, kategori, harga, dingin));
                        }
                    }

                    case 2 -> {
                        System.out.println("\n>>> DAFTAR MENU RESTO & SIMULASI POLIMORFISME <<<");
                        smartResto.lihatSemuaMenu();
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
                                smartResto.cariMenu(scanner.nextLine());
                            } else if (modeCari == 2) {
                                System.out.print("Masukkan Kategori Menu: ");
                                smartResto.cariMenu(scanner.nextLine(), true);
                            } else if (modeCari == 3) {
                                System.out.print("Masukkan Batas Harga Maksimal (Rp): ");
                                double maxHarga = scanner.nextDouble();
                                scanner.nextLine();
                                smartResto.cariMenu(maxHarga);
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

                        smartResto.filterKategori(filter);
                    }

                    case 5 -> {
                        System.out.println("\n>>> EDIT HARGA MENU <<<");
                        if (smartResto.getJumlahMenu() == 0) {
                            System.out.println("[-] Belum ada menu untuk diubah harganya.");
                            break;
                        }
                        smartResto.tampilkanDaftarHarga();
                        System.out.print("Pilih nomor menu: ");
                        int noMenu = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Harga Baru (Rp): ");
                        double hargaBaru = scanner.nextDouble();
                        scanner.nextLine();

                        smartResto.perbaruiHargaMenu(noMenu - 1, hargaBaru);
                    }

                    case 6 -> {
                        System.out.println("\n>>> LAPORAN RESTO <<<");
                        smartResto.tampilkanLaporan();
                    }

                    case 7 -> {
                        System.out.println("\n>>> KELOLA PELANGGAN MEMBER (AGGREGATION) <<<");
                        System.out.println("1. Tambah Pelanggan Baru");
                        System.out.println("2. Cari Pelanggan via ID");
                        System.out.println("3. Tampilkan Semua Pelanggan");
                        System.out.print("Pilih Opsi (1-3): ");
                        int menuPelanggan = scanner.nextInt();
                        scanner.nextLine();

                        if (menuPelanggan == 1) {
                            System.out.print("Masukkan ID Pelanggan   : ");
                            String id = scanner.nextLine();
                            System.out.print("Masukkan Nama Pelanggan : ");
                            String nama = scanner.nextLine();
                            smartResto.tambahPelanggan(new Pelanggan(id, nama));
                        } else if (menuPelanggan == 2) {
                            System.out.print("Masukkan ID Pelanggan yang dicari: ");
                            smartResto.cariPelanggan(scanner.nextLine().trim());
                        } else if (menuPelanggan == 3) {
                            smartResto.lihatSemuaPelanggan();
                        } else {
                            System.out.println("[-] Pilihan menu pelanggan tidak valid.");
                        }
                    }

                    case 8 -> {
                        System.out.println("\n>>> PEMESANAN MENU PELANGGAN (ASSOCIATION) <<<");
                        System.out.print("Masukkan ID Pelanggan Pemesan: ");
                        String inputId = scanner.nextLine().trim();

                        Pelanggan pemesan = smartResto.getPelanggan(inputId);

                        if (pemesan == null) {
                            System.out.println("[-] Gagal: Pelanggan belum terdaftar!");
                        } else if (smartResto.getJumlahMenu() == 0) {
                            System.out.println("[-] Gagal: Belum ada menu yang tersedia.");
                        } else {
                            smartResto.lihatSemuaMenu();
                            System.out.print("Pilih Nomor Menu yang Ingin Dipesan: ");
                            int noMenu = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noMenu >= 0 && noMenu < smartResto.getJumlahMenu()) {
                                MenuResto itemPesanan = smartResto.getMenuInt(noMenu);
                                TransaksiPesanan.prosesPesananMenu(pemesan, itemPesanan);
                            } else {
                                System.out.println("[-] Nomor menu tidak valid!");
                            }
                        }
                    }

                    case 9 -> smartResto.bacaLogTransaksi();

                    case 10 -> {
                        System.out.println("\nMenyimpan data sesi ke penyimpanan...");
                        smartResto.simpanDataKeFile();
                        System.out.println("==================================================");
                        System.out.println(" TERIMA KASIH TELAH MENGGUNAKAN SMARTRESTO SYSTEM");
                        System.out.println("==================================================");
                        isRunning = false;
                    }

                    default -> System.out.println("[-] Opsi menu tidak valid (pilih 1-10).");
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