import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class PesananDAO {
    public String pesanError;
    public int simpan(Pesanan pesanan) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int pesananId = simpanHeader(conn, pesanan);
                simpanDetailDanKurangiStok(conn, pesananId, pesanan);
                conn.commit();
                return pesananId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    private int simpanHeader(Connection conn, Pesanan pesanan) throws SQLException {
        String sql = "INSERT INTO pesanan (user_id, total_harga, metode_bayar) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, pesanan.user.id);
            stmt.setInt(2, pesanan.total());
            stmt.setString(3, pesanan.metodeBayar);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("ID pesanan tidak tersedia.");
            }
        }
    }

    private void simpanDetailDanKurangiStok(Connection conn, int pesananId, Pesanan pesanan) throws SQLException {
        String updateStokSql = "UPDATE kartu_pokemon SET stok = stok - ? WHERE id = ? AND stok >= ?";
        String insertDetailSql = "INSERT INTO pesanan_detail (pesanan_id, kartu_id, nama_kartu, harga_satuan, jumlah, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stokStmt = conn.prepareStatement(updateStokSql);
             PreparedStatement detailStmt = conn.prepareStatement(insertDetailSql)) {
            for (ItemKeranjang item : pesanan.daftarItem) {
                stokStmt.setInt(1, item.jumlah);
                stokStmt.setInt(2, item.kartu.id);
                stokStmt.setInt(3, item.jumlah);
                if (stokStmt.executeUpdate() == 0) {
                    throw new SQLException("Stok kartu \"" + item.kartu.nama + "\" tidak mencukupi.");
                }
                detailStmt.setInt(1, pesananId);
                detailStmt.setInt(2, item.kartu.id);
                detailStmt.setString(3, item.kartu.nama);
                detailStmt.setInt(4, item.kartu.harga);
                detailStmt.setInt(5, item.jumlah);
                detailStmt.setInt(6, item.subtotal());
                detailStmt.executeUpdate();
            }
        }
    }

    public List<Object[]> daftarPesanan(User user) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.waktu_pesan, u.nama_lengkap, u.role, p.metode_bayar, p.total_harga, "
                + "GROUP_CONCAT(CONCAT(d.nama_kartu, ' x', d.jumlah) ORDER BY d.id SEPARATOR ', ') AS rincian "
                + "FROM pesanan p "
                + "JOIN users u ON u.id = p.user_id "
                + "LEFT JOIN pesanan_detail d ON d.pesanan_id = p.id ");
        if (!user.isAdmin()) {
            sql.append("WHERE p.user_id = ? ");
        }
        sql.append("GROUP BY p.id, p.waktu_pesan, u.nama_lengkap, u.role, p.metode_bayar, p.total_harga "
                 + "ORDER BY p.waktu_pesan DESC, p.id DESC");
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            if (!user.isAdmin()) {
                stmt.setInt(1, user.id);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String rincian = rs.getString("rincian");
                    String pembeli = rs.getString("nama_lengkap") + " (" + rs.getString("role") + ")";
                    daftar.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("waktu_pesan"),
                            pembeli,
                            rincian == null ? "-" : rincian,
                            rs.getString("metode_bayar"),
                            Pesanan.rupiah(rs.getInt("total_harga"))
                    });
                }
            }
            return daftar;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }
}