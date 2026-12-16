package com.mycompany.smartresto;

import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idPelanggan;
    private String nama;

    public Pelanggan(String idPelanggan, String nama) throws Exception {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            throw new Exception("ID Pelanggan tidak boleh kosong!");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new Exception("Nama Pelanggan tidak boleh kosong!");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
    }

    public String getIdPelanggan() {
        return this.idPelanggan;
    }

    public String getNama() {
        return this.nama;
    }
}