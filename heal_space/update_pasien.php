<?php
include "koneksi.php";
$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $pasien_id = $data['pasien_id'];
    $nama = $data['nama'];
    $jenkel = $data['jenis_kelamin'];
    $tgl = $data['tanggal_lahir'];
    $email = $data['email'];

    $sql = "UPDATE pasien SET nama=?, jenis_kelamin=?, tanggal_lahir=?, email=? WHERE pasien_id=?";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("sssss", $nama, $jenkel, $tgl, $email, $pasien_id);

    if ($stmt->execute()) { 
        echo json_encode(["success" => true, "message" => "Data berhasil diupdate"]); 
    } else { 
        echo json_encode(["success" => false, "message" => $stmt->error]); 
    }
    $stmt->close();
}
?>