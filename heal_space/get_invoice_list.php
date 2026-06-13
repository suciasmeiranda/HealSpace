<?php
include "koneksi.php";
$sql = "SELECT i.*, b.tanggal_konsul, p.nama as nama_pasien, ps.nama as nama_psikolog
        FROM invoice i
        JOIN booking b ON i.booking_id = b.konsultasi_id
        JOIN pasien p ON b.pasien_id = p.pasien_id
        JOIN psikolog ps ON b.psikolog_id = ps.psikolog_id
        ORDER BY i.created_at DESC";
$result = $koneksi->query($sql);
$data = array();
while($row = $result->fetch_assoc()) { $data[] = $row; }
header('Content-Type: application/json');
echo json_encode($data);
?>