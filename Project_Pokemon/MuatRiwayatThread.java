import java.util.List;
import javax.swing.SwingUtilities;

public class MuatRiwayatThread extends Thread {
    private final HalamanRiwayat halaman;
    private final User user;
    private final int nomor;

    public MuatRiwayatThread(HalamanRiwayat halaman, User user, int nomor) {
        super("muat-riwayat-" + nomor);
        this.halaman = halaman;
        this.user = user;
        this.nomor = nomor;
    }

    @Override
    public void run() {
        PesananDAO dao = new PesananDAO();
        List<Object[]> daftar = dao.daftarPesanan(user);
        String alasan = dao.pesanError;
        SwingUtilities.invokeLater(() -> halaman.tampilkan(nomor, daftar, alasan));
    }
}
