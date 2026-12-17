package com.mycompany.smartresto.model;

import java.io.Serializable;

public class Pelanggan implements Serializable {

    private static final long serialVersionUID = 1L;
    private String idPelanggan;
    private String nama;

    public Pelanggan(String idPelanggan, String nama) {
        if (idPelanggan == null || idPelanggan.isBlank()) {
            throw new IllegalArgumentException("ID Pelanggan tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama Pelanggan tidak boleh kosong.");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }
}
