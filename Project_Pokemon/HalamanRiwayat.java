import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class HalamanRiwayat extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Waktu Pesanan", "Pembeli", "Kartu Dibeli", "Metode", "Total Harga"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel judul = Theme.label("Riwayat Pembelian", 24, true, Theme.BIRU);
    private final JLabel status = Theme.label(" ", 13, false, Theme.REDUP);
    private final JButton muatUlang = Theme.tombol("Muat Ulang", false);
    private final Main frame;
    private int nomorPemuatan;
    public HalamanRiwayat(Main frame) {
        super(new BorderLayout(0, 16));
        this.frame = frame;
        Theme.halaman(this);
        add(judul, BorderLayout.NORTH);
        JTable tabel = new JTable(model) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int baris = rowAtPoint(e.getPoint());
                int kolom = columnAtPoint(e.getPoint());
                return baris < 0 || kolom < 0 ? null : String.valueOf(getValueAt(baris, kolom));
            }
        };
        tabel.setRowHeight(30);
        tabel.setFillsViewportHeight(true);
        tabel.setGridColor(Theme.GARIS);
        tabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        int[] lebar = {45, 145, 155, 250, 105, 110};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JPanel isi = Theme.kartu(new BorderLayout(0, 8));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(status, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
        JButton kembali = Theme.tombol("← Kembali ke Beranda", false);
        kembali.addActionListener(e -> frame.bukaBeranda(false));
        muatUlang.addActionListener(e -> muat());
        JPanel bawah = Theme.panel(new BorderLayout());
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(muatUlang, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }
    public void muat() {
        User user = frame.getUserAktif();
        if (user == null) return;
        judul.setText(user.isAdmin() ? "Semua Riwayat Transaksi (Admin)" : "Riwayat Pembelian Saya");
        nomorPemuatan++;
        model.setRowCount(0);
        status.setForeground(Theme.REDUP);
        status.setText("Memuat riwayat...");
        status.setToolTipText(null);
        muatUlang.setEnabled(false);
        new MuatRiwayatThread(this, user, nomorPemuatan).start();
    }

    public void tampilkan(int nomor, List<Object[]> daftar, String pesanError) {
        if (nomor != nomorPemuatan) return;
        muatUlang.setEnabled(true);
        if (daftar == null) {
            status.setForeground(Theme.MERAH);
            status.setText("Gagal memuat riwayat. Arahkan kursor ke sini untuk detail.");
            status.setToolTipText(pesanError);
            return;
        }
        for (Object[] baris : daftar) {
            model.addRow(baris);
        }
        status.setForeground(Theme.REDUP);
        status.setText(daftar.isEmpty() ? "Belum ada transaksi." : daftar.size() + " transaksi ditemukan");
    }
}