-- 1. 
DROP DATABASE IF EXISTS heal_space;
CREATE DATABASE heal_space;
USE heal_space;

-- 2. Tabel Users (Manajemen Akun Staf)
CREATE TABLE users (
  user_id VARCHAR(30) PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  nama_lengkap VARCHAR(100) NOT NULL,
  role ENUM('admin', 'psikolog') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Tabel Psikolog 
CREATE TABLE psikolog (
  psikolog_id VARCHAR(20) PRIMARY KEY, -- Manual Input (Nomor Izin)
  nama VARCHAR(100) NOT NULL,
  spesialisasi VARCHAR(100) NOT NULL,
  harga_per_kunjungan INT NOT NULL,
  Jadwal_kunjungan VARCHAR(255) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);


-- 4. Tabel Pasien (Master Data Pasien)
CREATE TABLE pasien (
  pasien_id VARCHAR(10) PRIMARY KEY,
  user_id VARCHAR(30), -- Admin yang meregistrasi
  nama VARCHAR(100) NOT NULL,
  jenis_kelamin ENUM('l', 'p') NOT NULL,
  tanggal_lahir DATE NOT NULL,
  email VARCHAR(100) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- 5. Tabel Booking (Manajemen Jadwal Konsultasi)
CREATE TABLE booking (
  konsultasi_id VARCHAR(10) PRIMARY KEY,
  pasien_id VARCHAR(10),
  psikolog_id VARCHAR(10),
  tanggal_konsul DATE NOT NULL,
  jam_konsul TIME NOT NULL,
  keluhan TEXT,
  status ENUM('booking', 'selesai', 'dibatalkan') DEFAULT 'booking',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (pasien_id) REFERENCES pasien(pasien_id) ON DELETE CASCADE,
  FOREIGN KEY (psikolog_id) REFERENCES psikolog(psikolog_id) ON DELETE CASCADE
);

-- 6. Tabel Catatan Medis (Hasil Diagnosis Final)
CREATE TABLE catatan_medis (
  catatan_id INT AUTO_INCREMENT PRIMARY KEY,
  booking_id VARCHAR(10) NOT NULL,
  diagnosis TEXT NOT NULL,
  rekomendasi TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (booking_id) REFERENCES booking(konsultasi_id) ON DELETE CASCADE
);

-- 7. Tabel Invoice (Manajemen Keuangan)
CREATE TABLE invoice (
  invoice_id INT AUTO_INCREMENT PRIMARY KEY,
  booking_id VARCHAR(10) NOT NULL,
  total_bayar INT NOT NULL,
  status_bayar ENUM('belum lunas', 'lunas') DEFAULT 'belum lunas',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (booking_id) REFERENCES booking(konsultasi_id) ON DELETE CASCADE
);



-- DATA AWAL (DUMMY DATA) UNTUK TESTING
-- Data Akun Login
INSERT INTO users (user_id, username, password, nama_lengkap, role) VALUES 
('USR001', 'admin', '123', 'Administrator Utama', 'admin');

-- Data Master Psikolog
INSERT INTO psikolog (psikolog_id, nama, spesialisasi, harga_per_kunjungan, Jadwal_kunjungan) VALUES 
('19900101', 'Dr. Andi Pratama', 'Psikolog Klinis Dewasa', 150000, 'Senin - Jumat (09:00 - 17:00)'),
('19950512', 'Susi Susanti, M.Psi', 'Psikolog Anak & Remaja', 200000, 'Selasa - Sabtu (10:00 - 15:00)'),
('20001230', 'Budi Hartono, S.Psi', 'Konselor Pernikahan', 175000, 'Senin - Rabu (13:00 - 20:00)'),
('20240001', 'Citra Lestari, M.Psi', 'Psikolog Industri', 250000, 'Kamis - Minggu (08:00 - 12:00)');
