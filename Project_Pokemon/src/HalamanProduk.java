import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

public class HalamanProduk extends JPanel implements java.awt.event.ActionListener {
    private List<Product> daftarProduk;
    private JButton tombolBeli;
    private JButton tombolRefresh;
    private Main frame;

    private JTable tabelProduk;
    private DefaultTableModel modelTabel;
    private JSpinner spinnerJumlah;
    private JLabel labelStatus;

    public HalamanProduk(Main frame) {
        this.frame = frame;
        this.daftarProduk = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelAtas = new JPanel(new BorderLayout());
        JLabel judul = new JLabel("Katalog Produk Kartu Pokémon");
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));
        labelStatus = new JLabel("Siap");
        panelAtas.add(judul, BorderLayout.WEST);
        panelAtas.add(labelStatus, BorderLayout.EAST);

        String[] kolom = {"ID", "Nama Produk", "Jenis Produk", "Harga (Rp)", "Stok"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelProduk = new JTable(modelTabel);
        tabelProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tabelProduk);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        spinnerJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        tombolRefresh = new JButton("Muat Ulang");
        tombolRefresh.addActionListener(this);

        tombolBeli = new JButton("Beli Produk");
        tombolBeli.addActionListener(this);

        panelBawah.add(new JLabel("Jumlah:"));
        panelBawah.add(spinnerJumlah);
        panelBawah.add(tombolRefresh);
        panelBawah.add(tombolBeli);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    public void tampilkanProduk() {
        tombolBeli.setEnabled(false);
        tombolRefresh.setEnabled(false);
        labelStatus.setText("Memuat data produk...");

        SwingWorker<List<Product>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Product> doInBackground() {
                List<Product> hasil = new ArrayList<>();
                hasil.add(new Product(1, "Scarlet & Violet Booster Pack", "BoosterPack", 35000.0, 25));
                hasil.add(new Product(2, "Charizard ex League Battle Deck", "PokemonDeck", 285000.0, 10));
                hasil.add(new Product(3, "Paldean Fates Elite Trainer Box", "PokemonBox", 750000.0, 6));
                return hasil;
            }

            @Override
            protected void done() {
                try {
                    daftarProduk = get();
                    modelTabel.setRowCount(0);

                    for (Product p : daftarProduk) {
                        modelTabel.addRow(new Object[]{
                            p.getId_produk(),
                            p.getNama_produk(),
                            p.getJenis_produk(),
                            p.getHarga(),
                            p.getStok()
                        });
                    }

                    if (!daftarProduk.isEmpty()) {
                        tabelProduk.setRowSelectionInterval(0, 0);
                    }
                    labelStatus.setText("Total produk: " + daftarProduk.size());
                } catch (Exception ex) {
                    labelStatus.setText("Gagal memuat produk");
                    JOptionPane.showMessageDialog(
                        HalamanProduk.this,
                        "Terjadi kesalahan saat memuat produk: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    tombolBeli.setEnabled(true);
                    tombolRefresh.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    @Override
    public void actionPerformed(java.awt.event.ActionEvent e) {
        Object sumber = e.getSource();

        if (sumber == tombolRefresh) {
            tampilkanProduk();
        } else if (sumber == tombolBeli) {
            int barisTerpilih = tabelProduk.getSelectedRow();
            if (barisTerpilih < 0 || barisTerpilih >= daftarProduk.size()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Silakan pilih produk terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Product produkDipilih = daftarProduk.get(barisTerpilih);
            int jumlah = (Integer) spinnerJumlah.getValue();

            if (!produkDipilih.cekKetersediaan(jumlah)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Stok tidak mencukupi. Sisa stok: " + produkDipilih.getStok(),
                    "Stok Kurang",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            frame.getHalamanTransaksi().tambahItem(
                produkDipilih.getId_produk(),
                produkDipilih.getNama_produk(),
                jumlah,
                produkDipilih.getHarga(),
                produkDipilih
            );

            modelTabel.setValueAt(produkDipilih.getStok(), barisTerpilih, 4);
            frame.bukaTransaksi();
        }
    }
}