<?php
include "koneksi.php";

// Matikan pesan error mentah agar tidak mengganggu JSON
error_reporting(0);

$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $p_id    = $data['psikolog_id'];
    $nama    = $data['nama'];
    $spesial = $data['spesialisasi'];
    $harga   = (int)$data['harga_per_kunjungan']; // Pastikan jadi angka
    $jadwal  = $data['Jadwal_kunjungan'];

    // Pastikan koneksi dan query aman
    $sql = "UPDATE psikolog SET nama=?, spesialisasi=?, harga_per_kunjungan=?, Jadwal_kunjungan=? WHERE psikolog_id=?";
    $stmt = $koneksi->prepare($sql);
    
    if ($stmt) {
        $stmt->bind_param("ssiss", $nama, $spesial, $harga, $jadwal, $p_id);
        
        if ($stmt->execute()) {
            echo json_encode(["success" => true, "message" => "Update Berhasil"]);
        } else {
            echo json_encode(["success" => false, "message" => "Database Error: " . $stmt->error]);
        }
        $stmt->close();
    } else {
        echo json_encode(["success" => false, "message" => "Gagal menyiapkan query: " . $koneksi->error]);
    }
} else {
    echo json_encode(["success" => false, "message" => "Data tidak diterima"]);
}
?>