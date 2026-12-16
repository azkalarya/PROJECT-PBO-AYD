import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Main extends JFrame {
    public static final String KARTU_PRODUK = "PRODUK";
    public static final String KARTU_TRANSAKSI = "TRANSAKSI";

    private CardLayout cardLayout;
    private JPanel panelUtama;
    private HalamanProduk halamanProduk;
    private HalamanTransaksi halamanTransaksi;

    public Main() {
        setTitle("PokéStore - Aplikasi Penjualan Kartu Pokémon");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        panelUtama = new JPanel(cardLayout);

        halamanProduk = new HalamanProduk(this);
        halamanTransaksi = new HalamanTransaksi(this);

        panelUtama.add(halamanProduk, KARTU_PRODUK);
        panelUtama.add(halamanTransaksi, KARTU_TRANSAKSI);

        setLayout(new BorderLayout());
        add(panelUtama, BorderLayout.CENTER);

        // Buka halaman produk awal saat aplikasi mulai
        bukaProduk();
    }

    public void bukaProduk() {
        cardLayout.show(panelUtama, KARTU_PRODUK);
        halamanProduk.tampilkanProduk();
    }

    public void bukaTransaksi() {
        cardLayout.show(panelUtama, KARTU_TRANSAKSI);
    }

    public HalamanTransaksi getHalamanTransaksi() {
        return halamanTransaksi;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}