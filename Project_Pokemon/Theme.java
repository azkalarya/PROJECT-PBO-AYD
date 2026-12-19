import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

public class Theme {
    public static final Color BIRU = new Color(24, 52, 94);
    public static final Color BIRU_MUDA = new Color(232, 240, 254);
    public static final Color KUNING = new Color(255, 203, 5);
    public static final Color KUNING_TEPI = new Color(218, 165, 0);
    public static final Color MERAH = new Color(217, 48, 62);
    public static final Color HIJAU = new Color(25, 135, 84);
    public static final Color TEKS = new Color(33, 45, 62);
    public static final Color REDUP = new Color(96, 112, 128);
    public static final Color LATAR = new Color(244, 247, 251);
    public static final Color GARIS = new Color(210, 220, 232);
    public static final Color PUTIH = Color.WHITE;

    public static JLabel label(String teks, int ukuran, boolean tebal, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font(Font.SANS_SERIF, tebal ? Font.BOLD : Font.PLAIN, ukuran));
        label.setForeground(warna);
        return label;
    }

    public static JButton tombol(String teks, boolean utama) {
        return buatTombol(teks, utama ? KUNING : PUTIH, BIRU, utama ? KUNING_TEPI : GARIS, 9, 16, 14);
    }

    public static JButton tombolKecil(String teks, boolean utama) {
        return buatTombol(teks, utama ? KUNING : PUTIH, BIRU, utama ? KUNING_TEPI : GARIS, 5, 10, 13);
    }

    public static JButton tombolBahaya(String teks) {
        return buatTombol(teks, new Color(253, 237, 239), MERAH, new Color(245, 194, 199), 8, 14, 13);
    }

    private static JButton buatTombol(String teks, Color bg, Color fg, Color tepi, int padV, int padH, int font) {
        JButton tombol = new JButton(teks);
        tombol.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        tombol.setFont(new Font(Font.SANS_SERIF, Font.BOLD, font));
        tombol.setBackground(bg);
        tombol.setForeground(fg);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tepi),
                new EmptyBorder(padV, padH, padV, padH)));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel kartu(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(PUTIH);
        panel.setBorder(borderKartu(false));
        return panel;
    }

    public static Border borderKartu(boolean terpilih) {
        Color warnaGaris = terpilih ? BIRU : GARIS;
        int tebal = terpilih ? 2 : 1;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warnaGaris, tebal),
                new EmptyBorder(14, 14, 14, 14));
    }

    public static void halaman(JPanel panel) {
        panel.setBackground(LATAR);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
    }

    public static JPanel baris(String nama, String nilai, boolean tebal) {
        JPanel panel = panel(new BorderLayout(16, 0));
        panel.add(label(nama, 14, tebal, TEKS), BorderLayout.WEST);
        panel.add(label(nilai, 14, tebal, BIRU), BorderLayout.EAST);
        return panel;
    }

    public static JTextField inputField() {
        JTextField field = new JTextField();
        styleInput(field);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        styleInput(field);
        return field;
    }

    private static void styleInput(JTextField field) {
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        field.setForeground(TEKS);
        field.setBackground(PUTIH);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static Color warnaTipe(String tipe) {
        if (tipe == null) return REDUP;
        switch (tipe.toLowerCase()) {
            case "electric": return new Color(217, 155, 0);
            case "fire": return new Color(214, 69, 45);
            case "water": return new Color(36, 123, 206);
            case "grass": return new Color(46, 148, 79);
            case "psychic": return new Color(138, 63, 186);
            default: return new Color(108, 117, 125);
        }
    }

    public static ImageIcon muatGambarKartu(String path, String nama, String tipe, int lebar, int tinggi) {
        BufferedImage sumber = bacaGambar(path);
        if (sumber != null) {
            BufferedImage hasil = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = hasil.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setClip(new RoundRectangle2D.Float(0, 0, lebar, tinggi, 14, 14));
            g.drawImage(sumber, 0, 0, lebar, tinggi, null);
            g.dispose();
            return new ImageIcon(hasil);
        }
        return buatGambarFallback(nama, tipe, lebar, tinggi);
    }

    private static BufferedImage bacaGambar(String path) {
        if (path == null || path.trim().isEmpty()) return null;
        String bersih = path.trim();
        try {
            File langsung = new File(bersih);
            if (langsung.isFile()) {
                return ImageIO.read(langsung);
            }
            File appDir = direktoriAplikasi();
            if (appDir != null) {
                File relatifApp = new File(appDir, bersih);
                if (relatifApp.isFile()) {
                    return ImageIO.read(relatifApp);
                }
            }
            URL res = Theme.class.getResource(bersih.startsWith("/") ? bersih : "/" + bersih);
            if (res != null) {
                return ImageIO.read(res);
            }
        } catch (Exception ignored) {
            // Gunakan gambar cadangan bila gagal membaca file
        }
        return null;
    }

    public static File direktoriAplikasi() {
        try {
            File lokasi = new File(Theme.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return lokasi.isDirectory() ? lokasi : lokasi.getParentFile();
        } catch (Exception e) {
            return null;
        }
    }

    private static ImageIcon buatGambarFallback(String nama, String tipe, int lebar, int tinggi) {
        BufferedImage img = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color dasar = warnaTipe(tipe);
        g.setPaint(new GradientPaint(0, 0, dasar.brighter(), lebar, tinggi, dasar.darker()));
        g.fillRect(0, 0, lebar, tinggi);

        // Dekorasi Pokeball minimalis sebagai cadangan bila gambar belum tersedia
        int d = Math.min(lebar, tinggi) / 2;
        int x = (lebar - d) / 2;
        int y = (tinggi - d) / 2 - 10;
        g.setColor(new Color(255, 255, 255, 60));
        g.fillOval(x, y, d, d);
        g.setColor(new Color(255, 255, 255, 160));
        g.setStroke(new BasicStroke(3f));
        g.drawOval(x, y, d, d);
        g.drawLine(x, y + d / 2, x + d, y + d / 2);

        String inisial = (nama != null && !nama.isEmpty()) ? nama.substring(0, 1).toUpperCase() : "P";
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(PUTIH);
        g.drawString(inisial, (lebar - fm.stringWidth(inisial)) / 2, y + d / 2 + fm.getAscent() / 3);

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        FontMetrics fm2 = g.getFontMetrics();
        String labelTipe = tipe != null ? tipe.toUpperCase() : "POKEMON";
        g.drawString(labelTipe, (lebar - fm2.stringWidth(labelTipe)) / 2, tinggi - 14);
        g.dispose();
        return new ImageIcon(img);
    }
}
