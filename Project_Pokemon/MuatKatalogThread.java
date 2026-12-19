import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.SwingUtilities;

public class MuatKatalogThread extends Thread {
    private final int nomor;
    private final BiConsumer<List<KartuPokemon>, String> callback;

    public MuatKatalogThread(int nomor, BiConsumer<List<KartuPokemon>, String> callback) {
        super("muat-katalog-" + nomor);
        this.nomor = nomor;
        this.callback = callback;
    }

    @Override
    public void run() {
        KartuDAO dao = new KartuDAO();
        List<KartuPokemon> daftar = dao.semuaKartu();
        String alasan = dao.pesanError;
        SwingUtilities.invokeLater(() -> callback.accept(daftar, alasan));
    }
}
