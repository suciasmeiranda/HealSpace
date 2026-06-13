<?php
include "koneksi.php";

$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $p_id    = $data['psikolog_id'];
    $nama    = $data['nama'];
    $spesial = $data['spesialisasi'];
    $harga   = $data['harga_per_kunjungan'];
    $jadwal  = $data['Jadwal_kunjungan'];

    $sql = "INSERT INTO psikolog (psikolog_id, nama, spesialisasi, harga_per_kunjungan, Jadwal_kunjungan) VALUES (?, ?, ?, ?, ?)";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("sssis", $p_id, $nama, $spesial, $harga, $jadwal);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Data psikolog berhasil disimpan"]);
    } else {
        echo json_encode(["success" => false, "message" => $stmt->error]);
    }
    $stmt->close();
}
?>