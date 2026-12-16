package dao;

import model.Transaction;
import model.TransactionDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class TransactionDAO {

    public boolean saveTransaction(Transaction transaction) throws SQLException {
        String insertTransactionSql =
                "INSERT INTO transactions (id_customer, tanggal_transaksi, total_harga, status) VALUES (?, ?, ?, ?)";
        String insertDetailSql =
                "INSERT INTO transaction_details (id_transaksi, id_produk, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
        String updateStokSql =
                "UPDATE products SET stok = stok - ? WHERE id_produk = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transaction.hitungTotal();

            int generatedId;
            try (PreparedStatement stmtTrans = conn.prepareStatement(insertTransactionSql, Statement.RETURN_GENERATED_KEYS)) {
                stmtTrans.setInt(1, transaction.getId_customer());
                stmtTrans.setTimestamp(2, Timestamp.valueOf(transaction.getTanggal_transaksi()));
                stmtTrans.setDouble(3, transaction.getTotal_harga());
                stmtTrans.setString(4, transaction.getStatus());

                int affectedRows = stmtTrans.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Gagal menyimpan data transaksi.");
                }

                try (ResultSet keys = stmtTrans.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        transaction.setId_transaksi(generatedId);
                    } else {
                        throw new SQLException("Gagal mengambil ID transaksi yang baru dibuat.");
                    }
                }
            }

            try (PreparedStatement stmtDetail = conn.prepareStatement(insertDetailSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement stmtStok = conn.prepareStatement(updateStokSql)) {

                for (TransactionDetail detail : transaction.getDetails()) {
                    detail.setId_transaksi(generatedId);
                    detail.hitungSubtotal();

                    stmtDetail.setInt(1, generatedId);
                    stmtDetail.setInt(2, detail.getId_produk());
                    stmtDetail.setInt(3, detail.getJumlah());
                    stmtDetail.setDouble(4, detail.getHarga_satuan());
                    stmtDetail.setDouble(5, detail.getSubtotal());
                    stmtDetail.executeUpdate();

                    try (ResultSet detailKeys = stmtDetail.getGeneratedKeys()) {
                        if (detailKeys.next()) {
                            detail.setId_detail(detailKeys.getInt(1));
                        }
                    }

                    stmtStok.setInt(1, detail.getJumlah());
                    stmtStok.setInt(2, detail.getId_produk());
                    stmtStok.setInt(3, detail.getJumlah());
                    int stokUpdated = stmtStok.executeUpdate();
                    if (stokUpdated == 0) {
                        throw new SQLException("Stok tidak mencukupi atau produk tidak ditemukan untuk id_produk=" + detail.getId_produk());
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Ignore close exception
                }
            }
        }
    }
}
