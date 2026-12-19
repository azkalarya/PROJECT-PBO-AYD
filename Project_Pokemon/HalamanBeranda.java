import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HalamanBeranda extends JPanel {
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Main frame;
    private final Timer jam;

    private final JLabel infoUser = Theme.label("", 13, true, Theme.BIRU);
    private final JLabel statusJam = Theme.label("", 12, false, Theme.REDUP);
    private final JButton tombolAdmin = Theme.tombolKecil("Kelola Kartu", false);
    private final JPanel gridKartu = Theme.panel(new GridLayout(0, 3, 14, 14));
    private final JLabel statusMuat = Theme.label(" ", 13, false, Theme.REDUP);
    private final JLabel ringkasanKeranjang = Theme.label("Belum ada kartu dipilih", 15, true, Theme.BIRU);
    private final JButton tombolReset = Theme.tombol("Reset", false);
    private final JButton tombolBayar = Theme.tombol("Lanjut ke Pembayaran", true);

    private List<KartuPokemon> daftarKartu = new ArrayList<>();
    private final Map<Integer, Integer> keranjang = new LinkedHashMap<>();
    private int nomorPemuatan;

    public HalamanBeranda(Main frame) {
        super(new BorderLayout(0, 14));
        this.frame = frame;
        Theme.halaman(this);

        // Header atas
        JPanel header = Theme.kartu(new BorderLayout(12, 8));
        JPanel kiriHeader = Theme.panel(new GridLayout(2, 1, 0, 2));
        kiriHeader.add(Theme.label("PokéCard Store — Katalog Kartu", 22, true, Theme.BIRU));
        kiriHeader.add(infoUser);
        header.add(kiriHeader, BorderLayout.WEST);

        JPanel kananHeader = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kananHeader.add(statusJam);
        JButton tombolRiwayat = Theme.tombolKecil("Riwayat Pesanan", false);
        tombolRiwayat.addActionListener(e -> frame.bukaRiwayat());
        tombolAdmin.addActionListener(e -> frame.bukaAdmin());
        JButton tombolLogout = Theme.tombolBahaya("Logout");
        tombolLogout.addActionListener(e -> frame.logout());
        kananHeader.add(tombolRiwayat);
        kananHeader.add(tombolAdmin);
        kananHeader.add(tombolLogout);
        header.add(kananHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Area daftar kartu (scrollable)
        JPanel pembungkusGrid = Theme.panel(new BorderLayout());
        pembungkusGrid.add(gridKartu, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(pembungkusGrid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel tengah = Theme.panel(new BorderLayout(0, 6));
        tengah.add(scroll, BorderLayout.CENTER);
        tengah.add(statusMuat, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);

        // Footer keranjang
        JPanel footer = Theme.kartu(new BorderLayout(12, 0));
        footer.add(ringkasanKeranjang, BorderLayout.WEST);

        JPanel aksiFooter = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton tombolSegarkan = Theme.tombol("Muat Ulang", false);
        tombolSegarkan.addActionListener(e -> muatKatalog());
        tombolReset.addActionListener(e -> {
            keranjang.clear();
            renderKartu();
        });
        tombolBayar.addActionListener(e -> lanjutKePembayaran());
        aksiFooter.add(tombolSegarkan);
        aksiFooter.add(tombolReset);
        aksiFooter.add(tombolBayar);
        footer.add(aksiFooter, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        perbaruiJam();
        jam = new Timer(1000, e -> perbaruiJam());
        jam.start();
    }

    public void siapkanUntukUser(User user, boolean resetKeranjang) {
        infoUser.setText("Login sebagai: " + user.namaLengkap + " (" + user.role + ")");
        tombolAdmin.setVisible(user.isAdmin());
        if (resetKeranjang) {
            keranjang.clear();
        }
        muatKatalog();
    }

    public void muatKatalog() {
        nomorPemuatan++;
        int tiket = nomorPemuatan;
        statusMuat.setForeground(Theme.REDUP);
        statusMuat.setText("Memuat katalog kartu...");
        statusMuat.setToolTipText(null);
        new MuatKatalogThread(tiket, (daftar, error) -> tampilkanKatalog(tiket, daftar, error)).start();
    }

    private void tampilkanKatalog(int nomor, List<KartuPokemon> daftar, String error) {
        if (nomor != nomorPemuatan) return;
        if (daftar == null) {
            statusMuat.setForeground(Theme.MERAH);
            statusMuat.setText("Gagal memuat katalog. Pastikan MySQL berjalan dan database sudah diimpor.");
            statusMuat.setToolTipText(error);
            return;
        }
        this.daftarKartu = daftar;
        // Sinkronkan jumlah di keranjang dengan stok terbaru
        Iterator<Map.Entry<Integer, Integer>> it = keranjang.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> entry = it.next();
            KartuPokemon k = cariKartu(entry.getKey());
            if (k == null || k.stok <= 0) {
                it.remove();
            } else if (entry.getValue() > k.stok) {
                entry.setValue(k.stok);
            }
        }
        statusMuat.setForeground(Theme.REDUP);
        statusMuat.setText(daftar.isEmpty() ? "Belum ada kartu di katalog." : "Menampilkan " + daftar.size() + " kartu Pokémon — pilih 1 atau lebih kartu.");
        renderKartu();
    }

    private KartuPokemon cariKartu(int id) {
        for (KartuPokemon k : daftarKartu) {
            if (k.id == id) return k;
        }
        return null;
    }

    private void renderKartu() {
        gridKartu.removeAll();
        for (KartuPokemon kartu : daftarKartu) {
            gridKartu.add(buatCardUI(kartu));
        }
        gridKartu.revalidate();
        gridKartu.repaint();
        perbaruiRingkasan();
    }

    private JPanel buatCardUI(KartuPokemon kartu) {
        int qty = keranjang.getOrDefault(kartu.id, 0);
        JPanel card = Theme.kartu(new BorderLayout(0, 10));
        card.setBorder(Theme.borderKartu(qty > 0));

        // Baris atas: Tipe & Rarity
        JPanel atas = Theme.panel(new BorderLayout());
        atas.add(Theme.label(kartu.tipe.toUpperCase(), 11, true, Theme.warnaTipe(kartu.tipe)), BorderLayout.WEST);
        atas.add(Theme.label(kartu.rarity, 11, false, Theme.REDUP), BorderLayout.EAST);
        card.add(atas, BorderLayout.NORTH);

        // Tengah: Gambar + Nama + Harga + Stok
        JPanel tengah = Theme.panel(new BorderLayout(0, 8));
        JLabel gambar = new JLabel(Theme.muatGambarKartu(kartu.gambar, kartu.nama, kartu.tipe, 190, 145));
        gambar.setHorizontalAlignment(SwingConstants.CENTER);
        tengah.add(gambar, BorderLayout.CENTER);

        JPanel detail = Theme.panel(new GridLayout(3, 1, 0, 2));
        detail.add(Theme.label(kartu.nama, 16, true, Theme.BIRU));
        detail.add(Theme.label(Pesanan.rupiah(kartu.harga), 15, true, Theme.TEKS));
        detail.add(Theme.label(kartu.stok > 0 ? "Stok: " + kartu.stok : "Stok habis", 12, false,
                kartu.stok > 0 ? Theme.REDUP : Theme.MERAH));
        tengah.add(detail, BorderLayout.SOUTH);
        card.add(tengah, BorderLayout.CENTER);

        // Bawah: Kontrol pilih jumlah (- 0 +)
        JPanel kontrol = Theme.panel(new BorderLayout(8, 0));
        kontrol.setBorder(new EmptyBorder(4, 0, 0, 0));
        JButton kurang = Theme.tombolKecil("-", false);
        JLabel angka = Theme.label(String.valueOf(qty), 15, true, qty > 0 ? Theme.BIRU : Theme.REDUP);
        angka.setHorizontalAlignment(SwingConstants.CENTER);
        JButton tambah = Theme.tombolKecil(qty == 0 ? "+ Pilih" : "+", true);

        kurang.setEnabled(qty > 0);
        tambah.setEnabled(qty < kartu.stok);

        kurang.addActionListener(e -> ubahJumlah(kartu, -1));
        tambah.addActionListener(e -> ubahJumlah(kartu, 1));

        kontrol.add(kurang, BorderLayout.WEST);
        kontrol.add(angka, BorderLayout.CENTER);
        kontrol.add(tambah, BorderLayout.EAST);
        card.add(kontrol, BorderLayout.SOUTH);

        return card;
    }

    private void ubahJumlah(KartuPokemon kartu, int delta) {
        int saatIni = keranjang.getOrDefault(kartu.id, 0);
        int baru = Math.max(0, Math.min(kartu.stok, saatIni + delta));
        if (baru == 0) {
            keranjang.remove(kartu.id);
        } else {
            keranjang.put(kartu.id, baru);
        }
        renderKartu();
    }

    private void perbaruiRingkasan() {
        int jumlahKartu = 0;
        int jumlahJenis = keranjang.size();
        int totalHarga = 0;
        for (Map.Entry<Integer, Integer> entry : keranjang.entrySet()) {
            KartuPokemon k = cariKartu(entry.getKey());
            if (k != null) {
                jumlahKartu += entry.getValue();
                totalHarga += k.harga * entry.getValue();
            }
        }
        if (jumlahKartu == 0) {
            ringkasanKeranjang.setText("Belum ada kartu dipilih (boleh pilih lebih dari 1)");
            tombolReset.setEnabled(false);
            tombolBayar.setEnabled(false);
        } else {
            ringkasanKeranjang.setText(jumlahJenis + " jenis (" + jumlahKartu + " kartu) • Total: " + Pesanan.rupiah(totalHarga));
            tombolReset.setEnabled(true);
            tombolBayar.setEnabled(true);
        }
    }

    private void lanjutKePembayaran() {
        ArrayList<ItemKeranjang> itemDipilih = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : keranjang.entrySet()) {
            KartuPokemon k = cariKartu(entry.getKey());
            if (k != null && entry.getValue() > 0) {
                itemDipilih.add(new ItemKeranjang(k, entry.getValue()));
            }
        }
        if (itemDipilih.isEmpty()) return;
        frame.bukaPembayaran(itemDipilih);
    }

    private void perbaruiJam() {
        statusJam.setText("Aktif • " + LocalTime.now().format(FORMAT_JAM));
    }

    public void hentikanJam() {
        jam.stop();
    }
}
