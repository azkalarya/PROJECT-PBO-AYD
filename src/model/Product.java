package model;

public class Product {
    private int id_produk;
    private String nama_produk;
    private String jenis_produk;
    private double harga;
    private int stok;

    public Product() {
    }

    public Product(int id_produk, String nama_produk, String jenis_produk, double harga, int stok) {
        this.id_produk = id_produk;
        this.nama_produk = nama_produk;
        this.jenis_produk = jenis_produk;
        this.harga = harga;
        this.stok = stok;
    }

    public boolean cekKetersediaan(int jml) {
        return jml > 0 && this.stok >= jml;
    }

    public void kurangiStok(int jml) {
        if (jml <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (!cekKetersediaan(jml)) {
            throw new IllegalStateException("Stok produk '" + nama_produk + "' tidak mencukupi.");
        }
        this.stok -= jml;
    }

    public void tambahStok(int jml) {
        if (jml <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += jml;
    }

    public int getId_produk() {
        return id_produk;
    }

    public void setId_produk(int id_produk) {
        this.id_produk = id_produk;
    }

    public String getNama_produk() {
        return nama_produk;
    }

    public void setNama_produk(String nama_produk) {
        this.nama_produk = nama_produk;
    }

    public String getJenis_produk() {
        return jenis_produk;
    }

    public void setJenis_produk(String jenis_produk) {
        this.jenis_produk = jenis_produk;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    @Override
    public String toString() {
        return nama_produk + " (" + jenis_produk + ") - Rp" + harga + " [Stok: " + stok + "]";
    }
}
