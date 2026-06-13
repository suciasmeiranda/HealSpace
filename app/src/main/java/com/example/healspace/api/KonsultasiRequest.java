package com.example.healspace.api;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class KonsultasiRequest implements Serializable {
    @SerializedName("konsultasi_id")
    private final String konsultasiId;

    @SerializedName("pasien_id")
    private String pasienId;

    @SerializedName("psikolog_id")
    private String psikologId;

    @SerializedName("tanggal_konsul")
    private String tanggalKonsul;

    @SerializedName("jam_konsul")
    private String jamKonsul;

    @SerializedName("keluhan")
    private String keluhan;

    @SerializedName("diagnosis")
    private String diagnosis;

    @SerializedName("rekomendasi")
    private String rekomendasi;

    @SerializedName("status")
    private String status;

    @SerializedName("nama_pasien")
    private String namaPasien;

    @SerializedName("nama_psikolog")
    private String namaPsikolog;

    // Constructor untuk Simpan Booking
    public KonsultasiRequest(String konsultasiId, String pasienId, String psikologId, String tanggalKonsul, String jamKonsul, String keluhan) {
        this.konsultasiId = konsultasiId;
        this.pasienId = pasienId;
        this.psikologId = psikologId;
        this.tanggalKonsul = tanggalKonsul;
        this.jamKonsul = jamKonsul;
        this.keluhan = keluhan;
    }

    // Constructor untuk Update Catatan
    public KonsultasiRequest(String konsultasiId, String diagnosis, String rekomendasi) {
        this.konsultasiId = konsultasiId;
        this.diagnosis = diagnosis;
        this.rekomendasi = rekomendasi;
    }

    // Getters
    public String getKonsultasiId() { return konsultasiId; }
    public String getPasienId() { return pasienId; }
    public String getPsikologId() { return psikologId; }
    public String getTanggalKonsul() { return tanggalKonsul; }
    public String getJamKonsul() { return jamKonsul; }
    public String getKeluhan() { return keluhan; }
    public String getDiagnosis() { return diagnosis; }
    public String getRekomendasi() { return rekomendasi; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNamaPasien() { return namaPasien; }
    public String getNamaPsikolog() { return namaPsikolog; }
}
