package dao;

import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id_produk, nama_produk, jenis_produk, harga, stok FROM products";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }
        return products;
    }

    public Product getProductById(int idProduk) throws SQLException {
        String sql = "SELECT id_produk, nama_produk, jenis_produk, harga, stok FROM products WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduk);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean insertProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (nama_produk, jenis_produk, harga, stok) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getNama_produk());
            stmt.setString(2, product.getJenis_produk());
            stmt.setDouble(3, product.getHarga());
            stmt.setInt(4, product.getStok());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        product.setId_produk(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET nama_produk = ?, jenis_produk = ?, harga = ?, stok = ? WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getNama_produk());
            stmt.setString(2, product.getJenis_produk());
            stmt.setDouble(3, product.getHarga());
            stmt.setInt(4, product.getStok());
            stmt.setInt(5, product.getId_produk());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int idProduk) throws SQLException {
        String sql = "DELETE FROM products WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduk);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStok(int idProduk, int stokBaru) throws SQLException {
        String sql = "UPDATE products SET stok = ? WHERE id_produk = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, stokBaru);
            stmt.setInt(2, idProduk);
            return stmt.executeUpdate() > 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id_produk"),
                rs.getString("nama_produk"),
                rs.getString("jenis_produk"),
                rs.getDouble("harga"),
                rs.getInt("stok")
        );
    }
}
