<?php
include "koneksi.php";
$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $k_id  = $data['konsultasi_id']; 
    $diag  = $data['diagnosis'];
    $rekom = $data['rekomendasi'];

    $check = $koneksi->query("SELECT catatan_id FROM catatan_medis WHERE booking_id = '$k_id'");
    
    if ($check->num_rows > 0) {
        $sql = "UPDATE catatan_medis SET diagnosis = ?, rekomendasi = ? WHERE booking_id = ?";
    } else {
        $sql = "INSERT INTO catatan_medis (diagnosis, rekomendasi, booking_id) VALUES (?, ?, ?)";
    }
    
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("sss", $diag, $rekom, $k_id);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Catatan berhasil disimpan"]);
    } else {
        echo json_encode(["success" => false, "message" => "Gagal simpan: " . $stmt->error]);
    }
}
?>