<?php
include "koneksi.php";

// Ambil semua data psikolog dari yang terbaru
$sql = "SELECT * FROM psikolog ORDER BY created_at DESC";
$result = $koneksi->query($sql);

$data = array();
while($row = $result->fetch_assoc()) {
    $data[] = $row;
}

header('Content-Type: application/json');
echo json_encode($data);
?>