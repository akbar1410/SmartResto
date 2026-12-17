package com.mycompany.smartresto.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Mengelola daftar {@link MenuResto}, data {@link Pelanggan}, aturan bisnis,
 * dan persistensi berkas (.dat dan .txt) pada sistem SmartResto.
 */
public class Restoran {

    public static final String DEFAULT_FILE_DATABASE = "data_smartresto.dat";
    public static final String DEFAULT_FILE_LOG = "log_transaksi_resto.txt";
    public static final int PORSI_MINIMAL = 1;
    public static final int RATING_STANDAR = 5;

    private String namaResto;
    private final String fileDatabase;
    private final String fileLog;
    private DapurUtama dapurUtama;
    private ArrayList<MenuResto> daftarMenu;
    private HashMap<String, Pelanggan> dataPelanggan;

    public Restoran(String namaResto) {
        this(namaResto, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public Restoran(String namaResto, String fileDatabase, String fileLog) {
        if (namaResto == null || namaResto.isBlank()) {
            throw new IllegalArgumentException("Nama restoran tidak boleh kosong.");
        }
        this.namaResto = namaResto.trim();
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.dapurUtama = new DapurUtama("Dapur Utama SmartResto", 12);
        this.daftarMenu = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public String getNamaResto() {
        return namaResto;
    }

    public void tambahMenu(MenuResto menuBaru) {
        if (menuBaru == null) {
            throw new IllegalArgumentException("Objek menu tidak boleh null.");
        }
        daftarMenu.add(menuBaru);
    }

    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelangganBaru.getIdPelanggan())) {
            throw new IllegalArgumentException("ID Pelanggan '" + pelangganBaru.getIdPelanggan() + "' sudah terdaftar.");
        }
        dataPelanggan.put(pelangganBaru.getIdPelanggan(), pelangganBaru);
    }

    public void perbaruiHargaMenu(int index, double hargaBaru) throws Exception {
        if (index < 0 || index >= daftarMenu.size()) {
            throw new IndexOutOfBoundsException("Indeks menu tidak ditemukan.");
        }
        daftarMenu.get(index).setHarga(hargaBaru);
    }

    public void hapusMenu(int index) {
        if (index < 0 || index >= daftarMenu.size()) {
            throw new IndexOutOfBoundsException("Indeks menu tidak valid.");
        }
        daftarMenu.remove(index);
        MenuResto.totalMenuBerhasilDibuat = daftarMenu.size();
    }

    /**
     * Memproses pesanan pelanggan, menghitung total pembayaran, dan menulis log transaksi.
     *
     * @param idPelanggan ID pelanggan yang terdaftar
     * @param indexMenu   indeks menu yang dipilih
     * @param jumlahPorsi jumlah porsi pesanan
     * @param metodeBayar metode pembayaran yang dipilih
     * @return ringkasan transaksi yang telah dicatat
     * @throws IOException jika gagal menulis ke berkas log transaksi
     */
    public String prosesPesanan(String idPelanggan, int indexMenu, int jumlahPorsi, String metodeBayar) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank()) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        Pelanggan pelanggan = dataPelanggan.get(idPelanggan.trim());
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan dengan ID '" + idPelanggan + "' tidak ditemukan.");
        }
        if (jumlahPorsi < PORSI_MINIMAL) {
            throw new IllegalArgumentException("Jumlah porsi minimal " + PORSI_MINIMAL + ".");
        }
        MenuResto menu = getMenuInt(indexMenu);
        double totalBayar = menu.getHarga() * jumlahPorsi;
        String barisLog = String.format(
            "[%s] Pelanggan: %s - %s | Menu: %s | Porsi: %d | Total: Rp%.0f | Bayar: %s",
            LocalDate.now(), pelanggan.getIdPelanggan(), pelanggan.getNama(), menu.getNama(), jumlahPorsi, totalBayar, metodeBayar
        );
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileLog, true))) {
            pw.println(barisLog);
        }
        return String.format(
            "Pelanggan : %s (%s)\nMenu      : %s\nPorsi     : %d\nMetode    : %s\nTotal Bayar: Rp%.0f",
            pelanggan.getNama(), pelanggan.getIdPelanggan(), menu.getNama(), jumlahPorsi, metodeBayar, totalBayar
        );
    }

    /**
     * Menyimpan daftar menu dan data pelanggan ke berkas serialisasi.
     *
     * @throws IOException jika terjadi kesalahan saat menulis berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarMenu);
            oos.writeObject(this.dataPelanggan);
        }
    }

    /**
     * Memuat ulang daftar menu dan data pelanggan dari berkas serialisasi.
     *
     * @throws IOException            jika terjadi kesalahan membaca berkas
     * @throws ClassNotFoundException jika definisi kelas serialisasi tidak sesuai
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(fileDatabase);
        if (!cekFile.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarMenu = (ArrayList<MenuResto>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            MenuResto.totalMenuBerhasilDibuat = this.daftarMenu.size();
        }
    }

    public String bacaLogTransaksiTeks() {
        File fileLogObj = new File(fileLog);
        if (!fileLogObj.exists()) {
            return "Belum ada riwayat transaksi di " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLogObj)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }

    public MenuResto getMenuInt(int index) {
        if (index < 0 || index >= daftarMenu.size()) {
            throw new IndexOutOfBoundsException("Indeks menu tidak valid.");
        }
        return daftarMenu.get(index);
    }

    public int getJumlahMenu() {
        return daftarMenu.size();
    }

    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    public List<MenuResto> getDaftarMenu() {
        return Collections.unmodifiableList(this.daftarMenu);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }
}
