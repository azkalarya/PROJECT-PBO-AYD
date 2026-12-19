CREATE DATABASE IF NOT EXISTS pokemon_store_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pokemon_store_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kartu_pokemon (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    tipe VARCHAR(50) NOT NULL,
    rarity VARCHAR(50) NOT NULL,
    harga INT NOT NULL,
    stok INT NOT NULL DEFAULT 10,
    gambar VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_harga INT NOT NULL,
    metode_bayar VARCHAR(50) NOT NULL DEFAULT 'QRIS',
    waktu_pesan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pesanan_detail (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pesanan_id INT NOT NULL,
    kartu_id INT NOT NULL,
    nama_kartu VARCHAR(100) NOT NULL,
    harga_satuan INT NOT NULL,
    jumlah INT NOT NULL,
    subtotal INT NOT NULL,
    FOREIGN KEY (pesanan_id) REFERENCES pesanan(id) ON DELETE CASCADE,
    FOREIGN KEY (kartu_id) REFERENCES kartu_pokemon(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Akun bawaan untuk uji coba Admin dan Customer
INSERT IGNORE INTO users (username, password, nama_lengkap, role) VALUES
('admin', 'admin123', 'Administrator Toko', 'ADMIN'),
('customer', 'cust123', 'Ash Ketchum', 'CUSTOMER');

-- Data awal kartu Pokemon
INSERT INTO kartu_pokemon (nama, tipe, rarity, harga, stok, gambar)
SELECT * FROM (
    SELECT 'Pikachu VMAX' AS nama, 'Electric' AS tipe, 'Ultra Rare' AS rarity, 250000 AS harga, 15 AS stok, 'assets/pikachu.png' AS gambar
    UNION ALL SELECT 'Charizard GX', 'Fire', 'Secret Rare', 850000, 5, 'assets/charizard.png'
    UNION ALL SELECT 'Squirtle Classic', 'Water', 'Common', 75000, 20, 'assets/squirtle.png'
    UNION ALL SELECT 'Bulbasaur Holo', 'Grass', 'Rare', 120000, 18, 'assets/bulbasaur.png'
    UNION ALL SELECT 'Gengar EX', 'Psychic', 'Ultra Rare', 420000, 8, 'assets/gengar.png'
    UNION ALL SELECT 'Eevee Shiny', 'Normal', 'Holo Rare', 195000, 12, 'assets/eevee.png'
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM kartu_pokemon LIMIT 1);
