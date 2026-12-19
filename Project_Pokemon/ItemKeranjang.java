public class ItemKeranjang {
    KartuPokemon kartu;
    int jumlah;
    public ItemKeranjang(KartuPokemon kartu, int jumlah) {
        this.kartu = kartu;
        this.jumlah = jumlah;
    }
    public int subtotal() {
        return kartu.harga * jumlah;
    }
}