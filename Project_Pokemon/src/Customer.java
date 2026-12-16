import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private int id_customer;
    private String tipe_member;
    // private List<Transaction> riwayatTransaksi;

    public Customer(int id_user, String username, String password_hash, String nama,
                    int id_customer, String tipe_member) {
        super(id_user, username, password_hash, nama);
        this.id_customer = id_customer;
        this.tipe_member = tipe_member;
        // this.riwayatTransaksi = new ArrayList<>();
    }

    // public Transaction buatTransaksi() {
    //     Transaction transaksiBaru = new Transaction(this.id_customer);
    //     riwayatTransaksi.add(transaksiBaru);
    //     return transaksiBaru;
    // }

    // public List<Transaction> lihatRiwayat() {
    //     return riwayatTransaksi;
    // }

    // Getter
    public int getId_customer() { return id_customer; }
    public String getTipe_member() { return tipe_member; }
}