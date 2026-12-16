public abstract class User {
    private int id_user;
    private String username;
    private String Password;
    private String password_hash;
    private String nama;
    
    
    public User(int id_user, String username, String password_hash, String nama) {
        this.id_user = id_user;
        this.username = username;
        this.password_hash = password_hash;
        this.nama = nama;
    }
    
    public boolean login(String username, String pass) {
        return this.username.equals(username) && this.password_hash.equals(pass);
    }
    
    public void logout() {
        System.out.println(nama + " telah logout.");
    }
    
    // Getter
    public int getId_user() { return id_user; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }
    
}