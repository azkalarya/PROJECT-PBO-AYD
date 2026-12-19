import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Logger;

public class DatabaseHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/pokemon_store_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static boolean driverDimuat = false;

    public static Connection getConnection() throws SQLException {
        pastikanDriverDimuat();
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static synchronized void pastikanDriverDimuat() throws SQLException {
        if (driverDimuat) return;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverDimuat = true;
            return;
        } catch (ClassNotFoundException ignored) {
            // Coba muat otomatis dari folder lib/ jika dijalankan tanpa -cp
        }

        File jar = cariDriverJar();
        if (jar == null) {
            throw new SQLException("Driver MySQL (lib/mysql-connector-j-*.jar) tidak ditemukan.");
        }
        try {
            URLClassLoader loader = new URLClassLoader(new URL[]{jar.toURI().toURL()}, DatabaseHelper.class.getClassLoader());
            Driver driver = (Driver) Class.forName("com.mysql.cj.jdbc.Driver", true, loader).getDeclaredConstructor().newInstance();
            DriverManager.registerDriver(new DriverShim(driver));
            driverDimuat = true;
        } catch (Exception e) {
            throw new SQLException("Gagal memuat driver MySQL dari " + jar.getPath() + ": " + e.getMessage(), e);
        }
    }

    private static File cariDriverJar() {
        File[] kandidatDir = { new File("lib"), new File(Theme.direktoriAplikasi(), "lib") };
        for (File libDir : kandidatDir) {
            if (!libDir.isDirectory()) continue;
            File[] files = libDir.listFiles((dir, name) -> name.endsWith(".jar") && name.contains("mysql-connector"));
            if (files != null && files.length > 0) return files[0];
            File[] anyJar = libDir.listFiles((dir, name) -> name.endsWith(".jar"));
            if (anyJar != null && anyJar.length > 0) return anyJar[0];
        }
        return null;
    }

    private static class DriverShim implements Driver {
        private final Driver target;

        DriverShim(Driver target) {
            this.target = target;
        }

        @Override public Connection connect(String u, Properties p) throws SQLException { return target.connect(u, p); }
        @Override public boolean acceptsURL(String u) throws SQLException { return target.acceptsURL(u); }
        @Override public DriverPropertyInfo[] getPropertyInfo(String u, Properties p) throws SQLException { return target.getPropertyInfo(u, p); }
        @Override public int getMajorVersion() { return target.getMajorVersion(); }
        @Override public int getMinorVersion() { return target.getMinorVersion(); }
        @Override public boolean jdbcCompliant() { return target.jdbcCompliant(); }
        @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException { return target.getParentLogger(); }
    }
}
