<?php
include "koneksi.php";

// Ambil ID dari URL (Misal: delete_psikolog.php?id=PS001)
if (isset($_GET['id'])) {
    $id = $_GET['id'];

    $sql = "DELETE FROM psikolog WHERE psikolog_id = ?";
    $stmt = $koneksi->prepare($sql);
    $stmt->bind_param("s", $id);

    if ($stmt->execute()) {
        echo json_encode(["success" => true, "message" => "Data psikolog dihapus"]);
    } else {
        echo json_encode(["success" => false, "message" => "Gagal: " . $stmt->error]);
    }
    $stmt->close();
}
?>