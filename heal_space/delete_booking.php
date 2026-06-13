<?php
include "koneksi.php";
$id = $_GET['id'];
$sql = "DELETE FROM booking WHERE konsultasi_id = ?";
$stmt = $koneksi->prepare($sql);
$stmt->bind_param("s", $id);
if ($stmt->execute()) { echo json_encode(["success" => true]); }
else { echo json_encode(["success" => false, "message" => $koneksi->error]); }
?>