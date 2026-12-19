import javax.swing.SwingUtilities;

public class ProsesAuthTask implements Runnable {
    private final boolean modeRegister;
    private final String username;
    private final String password;
    private final String namaLengkap;
    private final String role;
    private final HalamanAuth halaman;

    public ProsesAuthTask(boolean modeRegister, String username, String password,
                          String namaLengkap, String role, HalamanAuth halaman) {
        this.modeRegister = modeRegister;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.halaman = halaman;
    }

    @Override
    public void run() {
        UserDAO dao = new UserDAO();
        User user = modeRegister
                ? dao.register(username, password, namaLengkap, role)
                : dao.login(username, password);
        String alasan = dao.pesanError;
        SwingUtilities.invokeLater(() -> halaman.selesaiAuth(user, alasan));
    }
}
