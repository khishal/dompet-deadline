    package model;

import java.time.LocalDate;

public class Transaksi {

    private int id;
    private LocalDate tanggal;
    private long jumlah;
    private int kategoriId;
    private Integer tugasId;
    private String catatan;

    public Transaksi(int id, LocalDate tanggal, long jumlah,
                     int kategoriId, Integer tugasId, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.tugasId = tugasId;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public LocalDate getTanggal() { return tanggal; }
    public long getJumlah() { return jumlah; }
    public int getKategoriId() { return kategoriId; }
    public Integer getTugasId() { return tugasId; }
    public String getCatatan() { return catatan; }

    public void setId(int id) { this.id = id; }
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }
    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }
    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }
    public void setTugasId(Integer tugasId) {
        this.tugasId = tugasId;
    }
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}
