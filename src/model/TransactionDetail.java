package model;

public class TransactionDetail {
    private int id_detail;
    private int id_transaksi;
    private int id_produk;
    private int jumlah;
    private double harga_satuan;
    private double subtotal;

    public TransactionDetail() {
    }

    public TransactionDetail(int id_produk, int jumlah, double harga_satuan) {
        this.id_produk = id_produk;
        this.jumlah = jumlah;
        this.harga_satuan = harga_satuan;
        this.subtotal = hitungSubtotal();
    }

    public TransactionDetail(int id_detail, int id_transaksi, int id_produk, int jumlah, double harga_satuan, double subtotal) {
        this.id_detail = id_detail;
        this.id_transaksi = id_transaksi;
        this.id_produk = id_produk;
        this.jumlah = jumlah;
        this.harga_satuan = harga_satuan;
        this.subtotal = subtotal;
    }

    public double hitungSubtotal() {
        this.subtotal = this.jumlah * this.harga_satuan;
        return this.subtotal;
    }

    public int getId_detail() {
        return id_detail;
    }

    public void setId_detail(int id_detail) {
        this.id_detail = id_detail;
    }

    public int getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(int id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public int getId_produk() {
        return id_produk;
    }

    public void setId_produk(int id_produk) {
        this.id_produk = id_produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
        hitungSubtotal();
    }

    public double getHarga_satuan() {
        return harga_satuan;
    }

    public void setHarga_satuan(double harga_satuan) {
        this.harga_satuan = harga_satuan;
        hitungSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
