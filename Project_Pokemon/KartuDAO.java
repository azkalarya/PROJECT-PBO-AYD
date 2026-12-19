import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class KartuDAO {
    public String pesanError;
    public List<KartuPokemon> semuaKartu() {
        String sql = "SELECT id, nama, tipe, rarity, harga, stok, gambar FROM kartu_pokemon ORDER BY id ASC";
        List<KartuPokemon> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                daftar.add(new KartuPokemon(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("tipe"),
                        rs.getString("rarity"),
                        rs.getInt("harga"),
                        rs.getInt("stok"),
                        rs.getString("gambar")));
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    public boolean tambahKartu(KartuPokemon kartu) {
        String sql = "INSERT INTO kartu_pokemon (nama, tipe, rarity, harga, stok, gambar) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kartu.nama);
            stmt.setString(2, kartu.tipe);
            stmt.setString(3, kartu.rarity);
            stmt.setInt(4, kartu.harga);
            stmt.setInt(5, kartu.stok);
            stmt.setString(6, kartu.gambar);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public boolean updateHargaStok(int id, int harga, int stok) {
        String sql = "UPDATE kartu_pokemon SET harga = ?, stok = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, harga);
            stmt.setInt(2, stok);
            stmt.setInt(3, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public boolean hapusKartu(int id) {
        String sql = "DELETE FROM kartu_pokemon WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }
}