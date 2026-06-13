<?php
include "koneksi.php";
$json = file_get_contents('php://input');
$data = json_decode($json, true);
if ($data) {
    $sql = "UPDATE booking SET pasien_id=?, psikolog_id=?, tanggal_konsul=?, jam_konsul=?, keluhan=? WHERE konsultasi_id=?";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("ssssss", $data['pasien_id'], $data['psikolog_id'], $data['tanggal_konsul'], $data['jam_konsul'], $data['keluhan'], $data['konsultasi_id']);
    if ($stmt->execute()) { echo json_encode(["success" => true]); }
    else { echo json_encode(["success" => false, "message" => $stmt->error]); }
}
?>