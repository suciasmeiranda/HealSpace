<?php
include "koneksi.php";
$k_id = $_GET['id'];

// 1. Ambil harga psikolog
$priceQuery = $koneksi->query("SELECT p.harga_per_kunjungan FROM booking b 
                             JOIN psikolog p ON b.psikolog_id = p.psikolog_id 
                             WHERE b.konsultasi_id = '$k_id'");
$priceData = $priceQuery->fetch_assoc();
$total = $priceData['harga_per_kunjungan'];

// 2. Buat Invoice
// Mengubah status di tabel booking dan memasukkan data ke tabel invoice
$koneksi->query("INSERT INTO invoice (booking_id, total_bayar) VALUES ('$k_id', '$total')");

// 3. Ubah Status Booking jadi 'selesai' (Pemicu kartu jadi merah di Android)
$koneksi->query("UPDATE booking SET status = 'selesai' WHERE konsultasi_id = '$k_id'");

echo json_encode(["success" => true, "message" => "Invoice terbit, Sesi Final!"]);
?>