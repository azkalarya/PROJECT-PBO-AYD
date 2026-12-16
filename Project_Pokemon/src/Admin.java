public class Admin extends User {

    public Admin(int id_user, String username, String password_hash, String nama) {
        super(id_user, username, password_hash, nama);
    }

    public void kelolaProduk() {
        System.out.println("Admin " + getNama() + " sedang mengelola data produk.");
    }

    public void ubahStatusTransaksi() {
        System.out.println("Admin " + getNama() + " mengubah status transaksi.");
    }
}