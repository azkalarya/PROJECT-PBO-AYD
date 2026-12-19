import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class DialogCheckout extends JDialog {
    private final Main frame;
    private final Pesanan pesanan;
    private final JLabel waktu = Theme.label("Sisa waktu 10 detik", 15, true, Theme.MERAH);
    private final JButton bayar = Theme.tombol("Konfirmasi Bayar", true);
    private final Timer timer;
    private long tenggat;
    private boolean menunggu;

    public DialogCheckout(Main frame, Pesanan pesanan) {
        super(frame, "Konfirmasi Pembayaran", true);
        this.frame = frame;
        this.pesanan = pesanan;

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        Theme.halaman(isi);

        JPanel header = Theme.panel(new GridLayout(2, 1, 0, 4));
        header.add(Theme.label("Konfirmasi Pembayaran", 22, true, Theme.BIRU));
        header.add(Theme.label("Segera konfirmasi sebelum waktu habis (10 detik).", 13, false, Theme.REDUP));
        isi.add(header, BorderLayout.NORTH);

        JPanel rincian = Theme.kartu(new GridLayout(0, 1, 0, 8));
        rincian.add(Theme.baris("Pembeli", pesanan.user.namaLengkap + " (" + pesanan.user.role + ")", false));
        rincian.add(Theme.baris("Metode Bayar", pesanan.metodeBayar, false));
        rincian.add(new JSeparator());
        for (ItemKeranjang item : pesanan.daftarItem) {
            rincian.add(Theme.baris(item.kartu.nama + " x" + item.jumlah, Pesanan.rupiah(item.subtotal()), false));
        }
        rincian.add(new JSeparator());
        rincian.add(Theme.baris("Total Bayar", Pesanan.rupiah(pesanan.total()), true));
        isi.add(rincian, BorderLayout.CENTER);

        JPanel bawah = Theme.panel(new BorderLayout(18, 0));
        bawah.add(waktu, BorderLayout.WEST);
        bawah.add(bayar, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);

        bayar.addActionListener(e -> konfirmasi());
        timer = new Timer(100, e -> perbaruiWaktu());

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (menunggu && perbaruiWaktu()) {
                    berhentiMenunggu();
                    dispose();
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                berhentiMenunggu();
            }
        });

        setContentPane(isi);
        getRootPane().setDefaultButton(bayar);
        pack();
        setMinimumSize(new Dimension(440, getPreferredSize().height));
        setResizable(false);
        setLocationRelativeTo(frame);
    }

    public void buka() {
        tenggat = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        menunggu = true;
        timer.start();
        setVisible(true);
    }

    private void berhentiMenunggu() {
        menunggu = false;
        timer.stop();
    }

    private boolean perbaruiWaktu() {
        if (!menunggu) return false;

        long sisaNanos = tenggat - System.nanoTime();
        long detik = 0;
        if (sisaNanos > 0) {
            detik = TimeUnit.NANOSECONDS.toSeconds(sisaNanos - 1) + 1;
        }

        if (detik > 0) {
            waktu.setText("Sisa waktu " + detik + " detik");
            return true;
        }

        berhentiMenunggu();
        dispose();
        frame.bukaBeranda(false);
        JOptionPane.showMessageDialog(frame,
                "Waktu pembayaran habis (10 detik), pesanan dibatalkan.",
                "Waktu Habis", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private void konfirmasi() {
        if (!perbaruiWaktu()) return;
        berhentiMenunggu();
        bayar.setEnabled(false);
        waktu.setForeground(Theme.BIRU);
        waktu.setText("Menyimpan pesanan...");
        Runnable tugas = new ProsesSimpanPesananTask(pesanan, this);
        new Thread(tugas, "simpan-pesanan").start();
    }

    public void tampilkanBerhasil(int id) {
        dispose();
        frame.pembayaranBerhasil();
        JOptionPane.showMessageDialog(frame,
                "Pembayaran berhasil!\nNomor Pesanan #" + id + " telah disimpan.",
                "Checkout Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanGagal(String alasan) {
        dispose();
        JOptionPane.showMessageDialog(frame,
                "Gagal menyimpan pesanan.\n" + alasan,
                "Checkout Gagal", JOptionPane.ERROR_MESSAGE);
    }
}
