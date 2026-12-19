import java.sql.*;

public class UserDAO {
    public String pesanError;

    public User login(String username, String password) {
        String sql = "SELECT id, username, nama_lengkap, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("nama_lengkap"),
                            rs.getString("role"));
                }
                pesanError = "Username atau password salah.";
                return null;
            }
        } catch (SQLException e) {
            pesanError = "Koneksi database gagal: " + e.getMessage();
            return null;
        }
    }

    public User register(String username, String password, String namaLengkap, String role) {
        String cekSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection()) {
            try (PreparedStatement cekStmt = conn.prepareStatement(cekSql)) {
                cekStmt.setString(1, username.trim());
                try (ResultSet rs = cekStmt.executeQuery()) {
                    if (rs.next()) {
                        pesanError = "Username sudah terdaftar. Gunakan username lain.";
                        return null;
                    }
                }
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, username.trim());
                insertStmt.setString(2, password);
                insertStmt.setString(3, namaLengkap.trim());
                insertStmt.setString(4, role);
                insertStmt.executeUpdate();
                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return new User(keys.getInt(1), username.trim(), namaLengkap.trim(), role);
                    }
                }
            }
            pesanError = "Gagal mendapatkan ID pengguna baru.";
            return null;
        } catch (SQLException e) {
            pesanError = "Registrasi gagal: " + e.getMessage();
            return null;
        }
    }
}
