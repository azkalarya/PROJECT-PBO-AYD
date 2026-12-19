import javax.swing.SwingUtilities;

public class ProsesSimpanPesananTask implements Runnable {
    private final Pesanan pesanan;
    private final DialogCheckout dialog;

    public ProsesSimpanPesananTask(Pesanan pesanan, DialogCheckout dialog) {
        this.pesanan = pesanan;
        this.dialog = dialog;
    }

    @Override
    public void run() {
        PesananDAO dao = new PesananDAO();
        int id = dao.simpan(pesanan);
        String alasan = dao.pesanError;

        if (id == -1) {
            SwingUtilities.invokeLater(() -> dialog.tampilkanGagal(alasan));
        } else {
            SwingUtilities.invokeLater(() -> dialog.tampilkanBerhasil(id));
        }
    }
}
