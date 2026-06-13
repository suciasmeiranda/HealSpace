<?php
include "koneksi.php";

$json = file_get_contents('php://input');
$data = json_decode($json, true);

if ($data) {
    $username = $data['username'];
    $password = $data['password'];

    $query = "SELECT * FROM users WHERE username = ?";
    $stmt = $koneksi->prepare($query);
    $stmt->bind_param("s", $username);
    $stmt->execute();
    $result = $stmt->get_result();

    if ($result->num_rows === 1) {
        $user = $result->fetch_assoc();
        if ($password === $user['password']) {
            echo json_encode([
                "success" => true,
                "message" => "Login Berhasil",
                "user_id" => $user['user_id'],
                "username" => $user['nama_lengkap'],
                "role" => $user['role']
            ]);
        } else {
            echo json_encode(["success" => false, "message" => "Password salah!"]);
        }
    } else {
        echo json_encode(["success" => false, "message" => "Username tidak ditemukan!"]);
    }
    $stmt->close();
}
?>