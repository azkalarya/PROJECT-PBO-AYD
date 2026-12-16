package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private int id_transaksi;
    private int id_customer;
    private LocalDateTime tanggal_transaksi;
    private double total_harga;
    private String status;
    private List<TransactionDetail> details;

    public Transaction() {
        this.tanggal_transaksi = LocalDateTime.now();
        this.status = "Pending";
        this.details = new ArrayList<>();
    }

    public Transaction(int id_customer) {
        this();
        this.id_customer = id_customer;
    }

    public Transaction(int id_transaksi, int id_customer, LocalDateTime tanggal_transaksi, double total_harga, String status) {
        this.id_transaksi = id_transaksi;
        this.id_customer = id_customer;
        this.tanggal_transaksi = tanggal_transaksi;
        this.total_harga = total_harga;
        this.status = status;
        this.details = new ArrayList<>();
    }

    public void addDetail(TransactionDetail detail) {
        if (detail != null) {
            this.details.add(detail);
            hitungTotal();
        }
    }

    public double hitungTotal() {
        double total = 0.0;
        for (TransactionDetail detail : details) {
            total += detail.hitungSubtotal();
        }
        this.total_harga = total;
        return this.total_harga;
    }

    public void ubahStatus(String s) {
        this.status = s;
    }

    public int getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(int id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public int getId_customer() {
        return id_customer;
    }

    public void setId_customer(int id_customer) {
        this.id_customer = id_customer;
    }

    public LocalDateTime getTanggal_transaksi() {
        return tanggal_transaksi;
    }

    public void setTanggal_transaksi(LocalDateTime tanggal_transaksi) {
        this.tanggal_transaksi = tanggal_transaksi;
    }

    public double getTotal_harga() {
        return total_harga;
    }

    public void setTotal_harga(double total_harga) {
        this.total_harga = total_harga;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<TransactionDetail> getDetails() {
        return details;
    }

    public void setDetails(List<TransactionDetail> details) {
        this.details = (details != null) ? details : new ArrayList<>();
        hitungTotal();
    }
}
