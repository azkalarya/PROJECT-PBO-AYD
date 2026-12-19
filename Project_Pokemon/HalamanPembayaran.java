import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class HalamanPembayaran extends JPanel {
    private final Main frame;
    private ArrayList<ItemKeranjang> daftarItem = new ArrayList<>();
    private final JPanel daftarPanel = Theme.panel(new GridLayout(0, 1, 0, 10));
    private final JComboBox<String> metodeBayar = new JComboBox<>(new String[]{"QRIS", "Transfer Bank", "E-Wallet (GoPay/OVO/DANA)"});
    private final JLabel labelTotal = Theme.label("Rp0", 22, true, Theme.BIRU);

    public HalamanPembayaran(Main frame) {
        super(new BorderLayout(0, 16));
        this.frame = frame;
        Theme.halaman(this);

        JPanel header = Theme.panel(new GridLayout(2, 1, 0, 4));
        header.add(Theme.label("Ringkasan & Pembayaran", 24, true, Theme.BIRU));
        header.add(Theme.label("Periksa daftar kartu yang dipilih sebelum memulai hitung mundur pembayaran 10 detik.", 13, false, Theme.REDUP));
        add(header, BorderLayout.NORTH);

        JPanel isiKartu = Theme.kartu(new BorderLayout(0, 16));
        JScrollPane scroll = new JScrollPane(daftarPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        isiKartu.add(scroll, BorderLayout.CENTER);

        JPanel ringkasanBawah = Theme.panel(new GridLayout(0, 1, 0, 12));
        ringkasanBawah.add(new JSeparator());

        JPanel barisMetode = Theme.panel(new BorderLayout(16, 0));
        barisMetode.add(Theme.label("Metode Pembayaran", 15, true, Theme.TEKS), BorderLayout.WEST);
        metodeBayar.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        metodeBayar.setBackground(Theme.PUTIH);
        barisMetode.add(metodeBayar, BorderLayout.EAST);
        ringkasanBawah.add(barisMetode);

        JPanel barisTotal = Theme.panel(new BorderLayout());
        barisTotal.add(Theme.label("Total Pembayaran", 18, true, Theme.TEKS), BorderLayout.WEST);
        barisTotal.add(labelTotal, BorderLayout.EAST);
        ringkasanBawah.add(barisTotal);

        isiKartu.add(ringkasanBawah, BorderLayout.SOUTH);
        add(isiKartu, BorderLayout.CENTER);

        JPanel bawah = Theme.panel(new BorderLayout());
        JButton kembali = Theme.tombol("← Kembali ke Beranda", false);
        kembali.addActionListener(e -> frame.bukaBeranda(false));
        JButton bayar = Theme.tombol("Bayar Sekarang (Timer 10 Detik)", true);
        bayar.addActionListener(e -> prosesBayar());
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(bayar, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }

    public void tampilkan(ArrayList<ItemKeranjang> itemDipilih) {
        this.daftarItem = new ArrayList<>(itemDipilih);
        daftarPanel.removeAll();
        int total = 0;
        for (ItemKeranjang item : daftarItem) {
            total += item.subtotal();
            JPanel baris = Theme.panel(new BorderLayout(12, 4));
            baris.add(Theme.label(item.kartu.nama + " (" + item.kartu.tipe + ")", 15, true, Theme.TEKS), BorderLayout.WEST);
            baris.add(Theme.label(item.jumlah + " x " + Pesanan.rupiah(item.kartu.harga) + " = " + Pesanan.rupiah(item.subtotal()),
                    15, false, Theme.BIRU), BorderLayout.EAST);
            daftarPanel.add(baris);
        }
        labelTotal.setText(Pesanan.rupiah(total));
        daftarPanel.revalidate();
        daftarPanel.repaint();
    }

    private void prosesBayar() {
        User user = frame.getUserAktif();
        if (user == null || daftarItem.isEmpty()) return;
        Pesanan pesanan = new Pesanan(user, daftarItem, String.valueOf(metodeBayar.getSelectedItem()));
        frame.bukaCheckout(pesanan);
    }
}
