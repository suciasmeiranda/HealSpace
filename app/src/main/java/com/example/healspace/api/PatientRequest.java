package com.example.healspace.api;

import java.io.Serializable;

public class PatientRequest implements Serializable {
    private String pasien_id;
    private String user_id;
    private String nama;
    private String jenis_kelamin;
    private String tanggal_lahir;
    private String email;

    public PatientRequest(String pasien_id, String user_id, String nama, String jenis_kelamin, String tanggal_lahir, String email) {
        this.pasien_id = pasien_id;
        this.user_id = user_id;
        this.nama = nama;
        this.jenis_kelamin = jenis_kelamin;
        this.tanggal_lahir = tanggal_lahir;
        this.email = email;
    }

    // Getters and Setters (optional for GSON but good practice)
    public String getPasienId() { return pasien_id; }
    public void setPasienId(String pasien_id) { this.pasien_id = pasien_id; }
    public String getUserId() { return user_id; }
    public void setUserId(String user_id) { this.user_id = user_id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getJenisKelamin() { return jenis_kelamin; }
    public void setJenisKelamin(String jenis_kelamin) { this.jenis_kelamin = jenis_kelamin; }
    public String getTanggalLahir() { return tanggal_lahir; }
    public void setTanggalLahir(String tanggal_lahir) { this.tanggal_lahir = tanggal_lahir; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
