import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class Pesanan {
    User user;
    ArrayList<ItemKeranjang> daftarItem;
    String metodeBayar;

    public Pesanan(User user, ArrayList<ItemKeranjang> daftarItem, String metodeBayar) {
        this.user = user;
        this.daftarItem = new ArrayList<>(daftarItem);
        this.metodeBayar = metodeBayar;
    }

    public int total() {
        int total = 0;
        for (ItemKeranjang item : daftarItem) {
            total += item.subtotal();
        }
        return total;
    }

    public int totalItem() {
        int count = 0;
        for (ItemKeranjang item : daftarItem) {
            count += item.jumlah;
        }
        return count;
    }

    public static String rupiah(int nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}
