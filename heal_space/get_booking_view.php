<?php
include "koneksi.php";

// Hanya tampilkan yang belum punya catatan medis
$sql = "SELECT b.*, p.nama as nama_pasien 
        FROM booking b 
        JOIN pasien p ON b.pasien_id = p.pasien_id 
        LEFT JOIN catatan_medis cm ON b.konsultasi_id = cm.booking_id
        WHERE cm.booking_id IS NULL AND b.status = 'booking'
        ORDER BY b.tanggal_konsul DESC";

$result = $koneksi->query($sql);
$data = array();
while($row = $result->fetch_assoc()) { $data[] = $row; }
header('Content-Type: application/json');
echo json_encode($data);
?>