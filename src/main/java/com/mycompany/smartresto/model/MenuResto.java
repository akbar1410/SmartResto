package com.mycompany.smartresto.model;

import java.io.Serializable;

public abstract class MenuResto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nama;
    private String kategori;
    private double harga;

    public static int totalMenuBerhasilDibuat = 0;

    public MenuResto(String nama, String kategori, double harga) throws Exception {
        if (nama == null || nama.trim().isEmpty()) {
            throw new Exception("Nama menu tidak boleh kosong!");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new Exception("Kategori menu tidak boleh kosong!");
        }
        if (harga <= 0) {
            throw new Exception("Harga menu harus lebih dari 0!");
        }

        this.nama = nama.trim();
        this.kategori = kategori.trim();
        this.harga = harga;
        totalMenuBerhasilDibuat++;
    }

    public String getNama() {
        return this.nama;
    }

    public void setNama(String nama) throws Exception {
        if (nama == null || nama.trim().isEmpty()) {
            throw new Exception("Nama menu tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public String getKategori() {
        return this.kategori;
    }

    public void setKategori(String kategori) throws Exception {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new Exception("Kategori menu tidak boleh kosong!");
        }
        this.kategori = kategori.trim();
    }

    public double getHarga() {
        return this.harga;
    }

    public void setHarga(double harga) throws Exception {
        if (harga <= 0) {
            throw new Exception("Harga baru tidak valid (harus lebih dari Rp0)!");
        }
        this.harga = harga;
    }

    public void tampilkanInfo() {
        System.out.printf("Nama: %-20s | Kategori: %-10s | Harga: Rp%.0f", this.nama, this.kategori, this.harga);
    }

    public abstract void penyajian();
}