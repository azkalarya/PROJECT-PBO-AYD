import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import javax.swing.*;

public class HalamanTransaksi extends JPanel implements java.awt.event.ActionListener {
    private Main frame;
    private Transaction transaksiAktif;
    private JButton tombolBayar;
    private JButton tombolKembali;

    private JTextArea areaDetail;
    private JLabel labelTotal;
    private JComboBox<String> comboStatus;
    private double totalSekarang = 0;

    public HalamanTransaksi(Main frame) {
        this.frame = frame;
        this.transaksiAktif = new Transaction(1, 1, LocalDateTime.now(), "PENDING");

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(new JLabel("Halaman Transaksi"), BorderLayout.NORTH);

        areaDetail = new JTextArea(8, 30);
        areaDetail.setEditable(false);
        add(new JScrollPane(areaDetail), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        comboStatus = new JComboBox<>(new String[]{"PENDING", "DIBAYAR", "SELESAI"});
        comboStatus.addActionListener(this);

        labelTotal = new JLabel("Total: Rp0");

        tombolKembali = new JButton("Kembali ke Produk");
        tombolKembali.addActionListener(this);

        tombolBayar = new JButton("Simpan Transaksi");
        tombolBayar.addActionListener(this);

        panelBawah.add(new JLabel("Status:"));
        panelBawah.add(comboStatus);
        panelBawah.add(labelTotal);
        panelBawah.add(tombolKembali);
        panelBawah.add(tombolBayar);

        add(panelBawah, BorderLayout.SOUTH);
    }

    public void tambahItem(int idProduk, String namaProduk, int jumlah, double hargaSatuan, Product produk) {
        if (produk != null) {
            produk.kurangStok(jumlah);
        }

        TransactionDetail detail = new TransactionDetail(1, 1, idProduk, jumlah, hargaSatuan);
        double subtotal = detail.hitungSubtotal();
        totalSekarang += subtotal;

        areaDetail.append(namaProduk + " x" + jumlah + " = Rp" + (long) subtotal + "\n");
        hitungTotal();
    }

    public void hitungTotal() {
        transaksiAktif.hitungTotal();
        labelTotal.setText("Total: Rp" + (long) totalSekarang);
    }

    public void simpanTransaksi() {
        String statusDipilih = (String) comboStatus.getSelectedItem();
        transaksiAktif.ubahStatus(statusDipilih);
        JOptionPane.showMessageDialog(
            this,
            "Transaksi disimpan! Status: " + statusDipilih + ", Total: Rp" + (long) totalSekarang
        );
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object sumber = e.getSource();
        if (sumber == tombolBayar) {
            simpanTransaksi();
        } else if (sumber == tombolKembali) {
            frame.bukaProduk();
        } else if (sumber == comboStatus) {
            transaksiAktif.ubahStatus((String) comboStatus.getSelectedItem());
        }
    }
}