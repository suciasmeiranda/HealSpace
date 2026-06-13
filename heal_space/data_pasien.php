<?php
include "koneksi.php";

$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $p_id = $data['pasien_id'];
    $u_id = $data['user_id'];
    $nama = $data['nama'];
    $jk   = $data['jenis_kelamin'];
    $tgl  = $data['tanggal_lahir'];
    $mail = $data['email'];

    $sql = "INSERT INTO pasien (pasien_id, user_id, nama, jenis_kelamin, tanggal_lahir, email) VALUES (?, ?, ?, ?, ?, ?)";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("ssssss", $p_id, $u_id, $nama, $jk, $tgl, $mail);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Data pasien berhasil disimpan"]);
    } else {
        echo json_encode(["success" => false, "message" => $stmt->error]);
    }
    $stmt->close();
}
?>