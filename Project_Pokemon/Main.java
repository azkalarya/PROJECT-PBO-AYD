import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class Main extends JFrame {
    private final CardLayout navigasi = new CardLayout();
    private final JPanel halaman = new JPanel(navigasi);

    private final HalamanAuth auth = new HalamanAuth(this);
    private final HalamanBeranda beranda = new HalamanBeranda(this);
    private final HalamanPembayaran pembayaran = new HalamanPembayaran(this);
    private final HalamanRiwayat riwayat = new HalamanRiwayat(this);
    private final HalamanAdmin admin = new HalamanAdmin(this);

    private User userAktif;

    public Main() {
        super("PokéCard Store");
        halaman.add(auth, "auth");
        halaman.add(beranda, "beranda");
        halaman.add(pembayaran, "pembayaran");
        halaman.add(riwayat, "riwayat");
        halaman.add(admin, "admin");

        setContentPane(halaman);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                beranda.hentikanJam();
            }
        });

        setPreferredSize(new Dimension(920, 680));
        pack();
        setMinimumSize(new Dimension(820, 580));
        setLocationRelativeTo(null);
        navigasi.show(halaman, "auth");
    }

    public User getUserAktif() {
        return userAktif;
    }

    public void berhasilLogin(User user) {
        this.userAktif = user;
        beranda.siapkanUntukUser(user, true);
        navigasi.show(halaman, "beranda");
    }

    public void logout() {
        int pilih = JOptionPane.showConfirmDialog(this,
                "Yakin ingin keluar dari akun " + userAktif.namaLengkap + "?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) return;
        this.userAktif = null;
        auth.resetForm();
        navigasi.show(halaman, "auth");
    }

    public void bukaBeranda(boolean muatUlang) {
        if (muatUlang) {
            beranda.muatKatalog();
        }
        navigasi.show(halaman, "beranda");
    }

    public void bukaPembayaran(ArrayList<ItemKeranjang> itemDipilih) {
        pembayaran.tampilkan(itemDipilih);
        navigasi.show(halaman, "pembayaran");
    }

    public void bukaCheckout(Pesanan pesanan) {
        new DialogCheckout(this, pesanan).buka();
    }

    public void pembayaranBerhasil() {
        if (userAktif != null) {
            beranda.siapkanUntukUser(userAktif, true);
        }
        navigasi.show(halaman, "beranda");
    }

    public void bukaRiwayat() {
        navigasi.show(halaman, "riwayat");
        riwayat.muat();
    }

    public void bukaAdmin() {
        if (userAktif != null && userAktif.isAdmin()) {
            navigasi.show(halaman, "admin");
            admin.muat();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
