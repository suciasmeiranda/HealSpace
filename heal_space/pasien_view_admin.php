<?php
include "koneksi.php";

$sql = "SELECT * FROM pasien ORDER BY created_at DESC";
$result = $koneksi->query($sql);

$pasien = array();
while($row = $result->fetch_assoc()) {
    $pasien[] = $row;
}

header('Content-Type: application/json');
echo json_encode($pasien);
?>