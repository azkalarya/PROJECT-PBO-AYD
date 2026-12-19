import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HalamanAuth extends JPanel {
    private final Main frame;
    private final CardLayout formLayout = new CardLayout();
    private final JPanel formContainer = Theme.panel(formLayout);

    // Komponen Login
    private final JTextField loginUser = Theme.inputField();
    private final JPasswordField loginPass = Theme.passwordField();
    private final JButton tombolLogin = Theme.tombol("Masuk", true);

    // Komponen Registrasi
    private final JTextField regNama = Theme.inputField();
    private final JTextField regUser = Theme.inputField();
    private final JPasswordField regPass = Theme.passwordField();
    private final JComboBox<String> regRole = new JComboBox<>(new String[]{"CUSTOMER", "ADMIN"});
    private final JButton tombolDaftar = Theme.tombol("Daftar & Masuk", true);

    private final JButton tabLogin = Theme.tombolKecil("Login", true);
    private final JButton tabDaftar = Theme.tombolKecil("Registrasi", false);
    private final JLabel status = Theme.label(" ", 13, false, Theme.MERAH);

    public HalamanAuth(Main frame) {
        super(new GridBagLayout());
        this.frame = frame;
        Theme.halaman(this);

        JPanel kartu = Theme.kartu(new BorderLayout(0, 14));

        // Header Toko
        JPanel kepala = Theme.panel(new BorderLayout(0, 6));
        JLabel judul = Theme.label("PokéCard Store", 26, true, Theme.BIRU);
        judul.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = Theme.label("Masuk atau daftar sebagai Customer / Admin", 13, false, Theme.REDUP);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(sub, BorderLayout.CENTER);

        // Switch Tab Login / Registrasi
        JPanel tabs = Theme.panel(new GridLayout(1, 2, 8, 0));
        tabs.setBorder(new EmptyBorder(8, 0, 0, 0));
        tabs.add(tabLogin);
        tabs.add(tabDaftar);
        kepala.add(tabs, BorderLayout.SOUTH);
        kartu.add(kepala, BorderLayout.NORTH);

        // Form Login & Form Registrasi
        formContainer.add(buatFormLogin(), "login");
        formContainer.add(buatFormRegistrasi(), "register");
        kartu.add(formContainer, BorderLayout.CENTER);

        // Footer status & info akun demo
        JPanel kaki = Theme.panel(new BorderLayout(0, 6));
        status.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel demo = Theme.label("Demo: admin/admin123  |  customer/cust123", 12, false, Theme.REDUP);
        demo.setHorizontalAlignment(SwingConstants.CENTER);
        kaki.add(status, BorderLayout.NORTH);
        kaki.add(demo, BorderLayout.SOUTH);
        kartu.add(kaki, BorderLayout.SOUTH);

        Dimension pref = kartu.getPreferredSize();
        kartu.setPreferredSize(new Dimension(430, Math.max(pref.height + 16, 530)));

        tabLogin.addActionListener(e -> pilihTab(false));
        tabDaftar.addActionListener(e -> pilihTab(true));

        add(kartu);
        pilihTab(false);
    }

    private JPanel buatFormLogin() {
        JPanel p = Theme.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;

        c.gridy = 0; c.insets = new Insets(4, 0, 4, 0);
        p.add(Theme.label("Username", 13, true, Theme.TEKS), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 12, 0);
        p.add(loginUser, c);

        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0);
        p.add(Theme.label("Password", 13, true, Theme.TEKS), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 18, 0);
        p.add(loginPass, c);

        c.gridy = 4; c.insets = new Insets(0, 0, 0, 0);
        p.add(tombolLogin, c);

        tombolLogin.addActionListener(e -> kirimLogin());
        loginPass.addActionListener(e -> kirimLogin());
        return p;
    }

    private JPanel buatFormRegistrasi() {
        JPanel p = Theme.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;

        c.gridy = 0; c.insets = new Insets(2, 0, 3, 0);
        p.add(Theme.label("Nama Lengkap", 13, true, Theme.TEKS), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 8, 0);
        p.add(regNama, c);

        c.gridy = 2; c.insets = new Insets(0, 0, 3, 0);
        p.add(Theme.label("Username", 13, true, Theme.TEKS), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 8, 0);
        p.add(regUser, c);

        c.gridy = 4; c.insets = new Insets(0, 0, 3, 0);
        p.add(Theme.label("Password", 13, true, Theme.TEKS), c);
        c.gridy = 5; c.insets = new Insets(0, 0, 8, 0);
        p.add(regPass, c);

        c.gridy = 6; c.insets = new Insets(0, 0, 3, 0);
        p.add(Theme.label("Daftar Sebagai", 13, true, Theme.TEKS), c);
        c.gridy = 7; c.insets = new Insets(0, 0, 12, 0);
        regRole.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        regRole.setBackground(Theme.PUTIH);
        p.add(regRole, c);

        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0);
        p.add(tombolDaftar, c);

        tombolDaftar.addActionListener(e -> kirimRegistrasi());
        return p;
    }

    private void pilihTab(boolean register) {
        setStatusText(" ");
        formLayout.show(formContainer, register ? "register" : "login");
        styleTab(tabLogin, !register);
        styleTab(tabDaftar, register);
    }

    private void styleTab(JButton btn, boolean aktif) {
        btn.setBackground(aktif ? Theme.BIRU : Theme.PUTIH);
        btn.setForeground(aktif ? Theme.PUTIH : Theme.BIRU);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(aktif ? Theme.BIRU : Theme.GARIS),
                new EmptyBorder(6, 10, 6, 10)));
    }

    private void kirimLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            tampilkanError("Username dan password wajib diisi.");
            return;
        }
        setLoading(true, "Memeriksa akun...");
        new Thread(new ProsesAuthTask(false, user, pass, "", "", this), "auth-login").start();
    }

    private void kirimRegistrasi() {
        String nama = regNama.getText().trim();
        String user = regUser.getText().trim();
        String pass = new String(regPass.getPassword());
        String role = String.valueOf(regRole.getSelectedItem());
        if (nama.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            tampilkanError("Semua kolom registrasi wajib diisi.");
            return;
        }
        setLoading(true, "Mendaftarkan akun...");
        new Thread(new ProsesAuthTask(true, user, pass, nama, role, this), "auth-register").start();
    }

    private void setLoading(boolean loading, String pesan) {
        tombolLogin.setEnabled(!loading);
        tombolDaftar.setEnabled(!loading);
        status.setForeground(loading ? Theme.BIRU : Theme.MERAH);
        setStatusText(pesan);
    }

    private void tampilkanError(String pesan) {
        status.setForeground(Theme.MERAH);
        setStatusText(pesan);
    }

    private void setStatusText(String pesan) {
        if (pesan == null || pesan.trim().isEmpty()) {
            status.setText(" ");
            status.setToolTipText(null);
            return;
        }
        String aman = pesan.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        status.setText("<html><div style='text-align:center; width:280px;'>" + aman + "</div></html>");
        status.setToolTipText(pesan);
    }

    public void selesaiAuth(User user, String alasan) {
        setLoading(false, " ");
        if (user == null) {
            tampilkanError(alasan != null ? alasan : "Autentikasi gagal.");
            return;
        }
        resetForm();
        frame.berhasilLogin(user);
    }

    public void resetForm() {
        loginPass.setText("");
        regNama.setText("");
        regUser.setText("");
        regPass.setText("");
        setStatusText(" ");
    }
}
