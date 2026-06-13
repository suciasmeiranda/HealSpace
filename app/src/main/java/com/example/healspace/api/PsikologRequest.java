package com.example.healspace.api;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class PsikologRequest implements Serializable {
    @SerializedName("psikolog_id")
    private final String psikologId;

    @SerializedName("nama")
    private final String nama;

    @SerializedName("spesialisasi")
    private final String spesialisasi;

    @SerializedName("harga_per_kunjungan")
    private final int hargaPerKunjungan;

    @SerializedName("Jadwal_kunjungan")
    private final String jadwalKunjungan;

    public PsikologRequest(String psikologId, String nama, String spesialisasi, int hargaPerKunjungan, String jadwalKunjungan) {
        this.psikologId = psikologId;
        this.nama = nama;
        this.spesialisasi = spesialisasi;
        this.hargaPerKunjungan = hargaPerKunjungan;
        this.jadwalKunjungan = jadwalKunjungan;
    }

    public String getPsikologId() { return psikologId; }
    public String getNama() { return nama; }
    public String getSpesialisasi() { return spesialisasi; }
    public int getHargaPerKunjungan() { return hargaPerKunjungan; }
    public String getJadwalKunjungan() { return jadwalKunjungan; }
}
