public class Product {
    private int id_produk;
    private String nama_produk;
    private String jenis_produk;
    private double harga;
    private int stok;

    public Product(int id_produk, String nama_produk, String jenis_produk, double harga, int stok) {
        this.id_produk = id_produk;
        this.nama_produk = nama_produk;
        this.jenis_produk = jenis_produk;
        this.harga = harga;
        this.stok = stok;
    }

    public int getId_produk() {
        return id_produk;
    }

    public String getNama_produk() {
        return nama_produk;
    }

    public String getJenis_produk() {
        return jenis_produk;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public void kurangStok(int jml) {
        if (jml < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        }
        if (!cekKetersediaan(jml)) {
            throw new IllegalStateException("Stok tidak mencukupi.");
        }
        this.stok -= jml;
    }

    public void tambahStok(int jml) {
        if (jml < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        }
        this.stok += jml;
    }

    public boolean cekKetersediaan(int jml) {
        return jml > 0 && this.stok >= jml;
    }
}