<?php
include "koneksi.php";
$json = file_get_contents('php://input');
$data = json_decode($json, true);
if ($data) {
    // Pastikan nama tabel adalah 'booking'
    $sql = "INSERT INTO booking (konsultasi_id, pasien_id, psikolog_id, tanggal_konsul, jam_konsul, keluhan, status) VALUES (?, ?, ?, ?, ?, ?, 'booking')";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("ssssss", $data['konsultasi_id'], $data['pasien_id'], $data['psikolog_id'], $data['tanggal_konsul'], $data['jam_konsul'], $data['keluhan']);
    if ($stmt->execute()) { echo json_encode(["success" => true]); }
    else { echo json_encode(["success" => false, "message" => $koneksi->error]); }
}
?>