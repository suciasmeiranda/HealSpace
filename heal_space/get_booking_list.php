<?php
include "koneksi.php";
// Hanya ambil yang statusnya 'booking' agar tidak campur dengan yang sudah selesai
$sql = "SELECT k.*, p.nama as nama_pasien, ps.nama as nama_psikolog 
        FROM booking k 
        JOIN pasien p ON k.pasien_id = p.pasien_id 
        JOIN psikolog ps ON k.psikolog_id = ps.psikolog_id 
        WHERE k.status = 'booking'
        ORDER BY k.tanggal_konsul ASC";
$result = $koneksi->query($sql);
$data = array();
while($row = $result->fetch_assoc()) { $data[] = $row; }
header('Content-Type: application/json');
echo json_encode($data);
?>