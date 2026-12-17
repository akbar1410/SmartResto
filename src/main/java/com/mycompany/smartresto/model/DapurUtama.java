package com.mycompany.smartresto.model;

public class DapurUtama {
    private String namaDapur;
    private int kapasitasKompor;

    public DapurUtama(String namaDapur, int kapasitasKompor) {
        this.namaDapur = namaDapur;
        this.kapasitasKompor = kapasitasKompor;
    }

    public void bukaDapur() {
        System.out.println("-> [" + namaDapur + "] siap beroperasi. Kapasitas: " + kapasitasKompor + " stasiun masak.");
    }
}