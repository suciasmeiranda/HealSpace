package com.example.healspace.api;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class InvoiceRequest implements Serializable {
    @SerializedName("invoice_id")
    private int invoiceId;

    @SerializedName("booking_id")
    private String bookingId;

    @SerializedName("total_bayar")
    private int totalBayar;

    @SerializedName("status_bayar")
    private String statusBayar;

    @SerializedName("nama_pasien")
    private String namaPasien;

    @SerializedName("nama_psikolog")
    private String namaPsikolog;

    @SerializedName("tanggal_konsul")
    private String tanggalKonsul;

    public int getInvoiceId() { return invoiceId; }
    public String getBookingId() { return bookingId; }
    public int getTotalBayar() { return totalBayar; }
    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }
    public String getNamaPasien() { return namaPasien; }
    public String getNamaPsikolog() { return namaPsikolog; }
    public String getTanggalKonsul() { return tanggalKonsul; }
}
