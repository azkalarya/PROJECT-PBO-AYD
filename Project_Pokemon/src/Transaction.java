import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transaction {
    private int id_transaksi;
    private int id_customer;
    private LocalDateTime tanggal_transaksi;
    private double total_harga;
    private String status;

    public Transaction(int id_transaksi, int id_customer, LocalDateTime tanggal_transaksi, String status) {
        this.id_transaksi = id_transaksi;
        this.id_customer = id_customer;
        this.tanggal_transaksi = tanggal_transaksi;
        this.status = status;
        this.total_harga = 0.0;
    }

    public double hitungTotal() {
        double total = 0.0;
        this.total_harga = total;
        return this.total_harga;
    }

    public void ubahStatus(String s) {
        this.status = s;
    }
}