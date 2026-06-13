<?php include "koneksi.php";
if (isset($_GET['id'])) { $invoice_id = $_GET['id'];

// Update status invoice menjadi lunas
$sql = "UPDATE invoice SET status_bayar = 'lunas' WHERE invoice_id = ?";
$stmt = $koneksi->prepare($sql);
$stmt->bind_param("i", $invoice_id);

if ($stmt->execute()) {
    echo json_encode(["success" => true, "message" => "Pembayaran berhasil dicatat"]);
} else {
    echo json_encode(["success" => false, "message" => "Gagal: " . $stmt->error]);
}
$stmt->close();
} ?>