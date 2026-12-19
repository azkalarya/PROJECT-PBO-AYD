import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HalamanAdmin extends JPanel {
    private final Main frame;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Kartu", "Tipe", "Rarity", "Harga", "Stok", "Path Gambar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private final JTextField inputNama = Theme.inputField();
    private final JComboBox<String> inputTipe = new JComboBox<>(new String[]{"Electric", "Fire", "Water", "Grass", "Psychic", "Normal"});
    private final JComboBox<String> inputRarity = new JComboBox<>(new String[]{"Common", "Rare", "Holo Rare", "Ultra Rare", "Secret Rare"});
    private final JTextField inputHarga = Theme.inputField();
    private final JTextField inputStok = Theme.inputField();
    private final JTextField inputGambar = Theme.inputField();
    private final JLabel status = Theme.label(" ", 13, false, Theme.REDUP);
    private int nomorPemuatan;

    public HalamanAdmin(Main frame) {
        super(new BorderLayout(0, 14));
        this.frame = frame;
        Theme.halaman(this);

        JPanel header = Theme.panel(new BorderLayout());
        header.add(Theme.label("Panel Admin — Kelola Kartu Pokémon", 22, true, Theme.BIRU), BorderLayout.WEST);
        JButton kembali = Theme.tombol("← Kembali ke Beranda", false);
        kembali.addActionListener(e -> frame.bukaBeranda(true));
        header.add(kembali, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabel kartu
        tabel.setRowHeight(28);
        tabel.setFillsViewportHeight(true);
        tabel.setGridColor(Theme.GARIS);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiDariBarisTerpilih();
        });
        JPanel panelTabel = Theme.kartu(new BorderLayout(0, 8));
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        panelTabel.add(status, BorderLayout.SOUTH);

        // Form tambah / edit kartu
        JPanel form = Theme.kartu(new GridBagLayout());
        form.setPreferredSize(new Dimension(290, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;

        int row = 0;
        c.gridy = row++; c.insets = new Insets(0, 0, 8, 0);
        form.add(Theme.label("Tambah / Ubah Kartu", 16, true, Theme.BIRU), c);

        row = tambahBarisForm(form, c, row, "Nama Kartu", inputNama);
        row = tambahBarisForm(form, c, row, "Tipe", inputTipe);
        row = tambahBarisForm(form, c, row, "Rarity", inputRarity);
        row = tambahBarisForm(form, c, row, "Harga (Rp)", inputHarga);
        row = tambahBarisForm(form, c, row, "Stok", inputStok);
        row = tambahBarisForm(form, c, row, "Gambar (opsional)", inputGambar);
        inputGambar.setText("assets/pikachu.png");

        JPanel tombolPanel = Theme.panel(new GridLayout(3, 1, 0, 6));
        JButton tambahBtn = Theme.tombol("Tambah Kartu Baru", true);
        JButton updateBtn = Theme.tombol("Update Harga & Stok Terpilih", false);
        JButton hapusBtn = Theme.tombolBahaya("Hapus Kartu Terpilih");
        tambahBtn.addActionListener(e -> tambahKartu());
        updateBtn.addActionListener(e -> updateKartu());
        hapusBtn.addActionListener(e -> hapusKartu());
        tombolPanel.add(tambahBtn);
        tombolPanel.add(updateBtn);
        tombolPanel.add(hapusBtn);

        c.gridy = row; c.insets = new Insets(8, 0, 0, 0);
        form.add(tombolPanel, c);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelTabel, form);
        split.setResizeWeight(0.68);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    private int tambahBarisForm(JPanel form, GridBagConstraints c, int row, String label, JComponent comp) {
        c.gridy = row++; c.insets = new Insets(2, 0, 2, 0);
        form.add(Theme.label(label, 12, true, Theme.TEKS), c);
        c.gridy = row++; c.insets = new Insets(0, 0, 6, 0);
        comp.setBackground(Theme.PUTIH);
        form.add(comp, c);
        return row;
    }

    public void muat() {
        nomorPemuatan++;
        int tiket = nomorPemuatan;
        status.setText("Memuat data kartu...");
        new MuatKatalogThread(tiket, (daftar, error) -> {
            if (tiket != nomorPemuatan) return;
            model.setRowCount(0);
            if (daftar == null) {
                status.setForeground(Theme.MERAH);
                status.setText("Gagal memuat: " + error);
                return;
            }
            for (KartuPokemon k : daftar) {
                model.addRow(new Object[]{k.id, k.nama, k.tipe, k.rarity, k.harga, k.stok, k.gambar});
            }
            status.setForeground(Theme.REDUP);
            status.setText("Total " + daftar.size() + " kartu terdaftar.");
        }).start();
    }

    private void isiDariBarisTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) return;
        inputNama.setText(String.valueOf(model.getValueAt(row, 1)));
        inputTipe.setSelectedItem(String.valueOf(model.getValueAt(row, 2)));
        inputRarity.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
        inputHarga.setText(String.valueOf(model.getValueAt(row, 4)));
        inputStok.setText(String.valueOf(model.getValueAt(row, 5)));
        inputGambar.setText(String.valueOf(model.getValueAt(row, 6)));
    }

    private void tambahKartu() {
        try {
            String nama = inputNama.getText().trim();
            if (nama.isEmpty()) throw new IllegalArgumentException("Nama kartu wajib diisi.");
            int harga = Integer.parseInt(inputHarga.getText().trim());
            int stok = Integer.parseInt(inputStok.getText().trim());
            if (harga <= 0 || stok < 0) throw new IllegalArgumentException("Harga harus > 0 dan stok >= 0.");
            KartuPokemon k = new KartuPokemon(0, nama, String.valueOf(inputTipe.getSelectedItem()),
                    String.valueOf(inputRarity.getSelectedItem()), harga, stok, inputGambar.getText().trim());
            new Thread(() -> {
                KartuDAO dao = new KartuDAO();
                boolean ok = dao.tambahKartu(k);
                SwingUtilities.invokeLater(() -> {
                    if (ok) {
                        status.setForeground(Theme.HIJAU);
                        status.setText("Kartu berhasil ditambahkan.");
                        muat();
                    } else {
                        JOptionPane.showMessageDialog(this, "Gagal menambah kartu: " + dao.pesanError);
                    }
                });
            }, "admin-tambah-kartu").start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage());
        }
    }

    private void updateKartu() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris kartu di tabel terlebih dahulu.");
            return;
        }
        try {
            int id = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
            int harga = Integer.parseInt(inputHarga.getText().trim());
            int stok = Integer.parseInt(inputStok.getText().trim());
            new Thread(() -> {
                KartuDAO dao = new KartuDAO();
                boolean ok = dao.updateHargaStok(id, harga, stok);
                SwingUtilities.invokeLater(() -> {
                    if (ok) {
                        status.setForeground(Theme.HIJAU);
                        status.setText("Harga & stok kartu #" + id + " diperbarui.");
                        muat();
                    } else {
                        JOptionPane.showMessageDialog(this, "Gagal memperbarui kartu: " + dao.pesanError);
                    }
                });
            }, "admin-update-kartu").start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka valid.");
        }
    }

    private void hapusKartu() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kartu yang ingin dihapus.");
            return;
        }
        int id = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
        String nama = String.valueOf(model.getValueAt(row, 1));
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus kartu \"" + nama + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        new Thread(() -> {
            KartuDAO dao = new KartuDAO();
            boolean ok = dao.hapusKartu(id);
            SwingUtilities.invokeLater(() -> {
                if (ok) {
                    status.setForeground(Theme.HIJAU);
                    status.setText("Kartu \"" + nama + "\" dihapus.");
                    muat();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus kartu: " + dao.pesanError);
                }
            });
        }, "admin-hapus-kartu").start();
    }
}
