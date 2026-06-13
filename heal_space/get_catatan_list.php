<?php
include "koneksi.php";

// ORDER BY cm.created_at DESC artinya urutkan berdasarkan waktu buat, dari yang terbaru ke terlama
$sql = "SELECT cm.diagnosis, cm.rekomendasi, b.status, b.konsultasi_id, b.tanggal_konsul, 
               p.nama as nama_pasien, p.pasien_id, ps.nama as nama_psikolog 
        FROM catatan_medis cm
        JOIN booking b ON cm.booking_id = b.konsultasi_id
        JOIN pasien p ON b.pasien_id = p.pasien_id 
        JOIN psikolog ps ON b.psikolog_id = ps.psikolog_id
        ORDER BY cm.created_at DESC";

$result = $koneksi->query($sql);
$data = array();

while($row = $result->fetch_assoc()) {
    $data[] = $row;
}

header('Content-Type: application/json');
echo json_encode($data);
?>