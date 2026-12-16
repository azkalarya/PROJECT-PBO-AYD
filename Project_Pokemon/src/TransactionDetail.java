public class TransactionDetail {
    private int id_detail;
    private int id_transaksi;
    private int id_produk;
    private int jumlah;
    private double harga_satuan;
    private double subtotal;

    public TransactionDetail(int id_detail, int id_transaksi, int id_produk, int jumlah, double harga_satuan) {
        this.id_detail = id_detail;
        this.id_transaksi = id_transaksi;
        this.id_produk = id_produk;
        this.jumlah = jumlah;
        this.harga_satuan = harga_satuan;
        this.subtotal = hitungSubtotal();
    }

    public double hitungSubtotal() {
        this.subtotal = this.jumlah * this.harga_satuan;
        return this.subtotal;
    }

}