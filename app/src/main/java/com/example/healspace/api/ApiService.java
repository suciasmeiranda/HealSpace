package com.example.healspace.api;

import com.example.healspace.api.InvoiceRequest;
import com.example.healspace.api.KonsultasiRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @POST("login.php")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("data_pasien.php")
    Call<LoginResponse> insertPasien(@Body PatientRequest patientRequest);

    @POST("update_pasien.php")
    Call<LoginResponse> updatePasien(@Body PatientRequest patientRequest);

    @GET("delete_pasien.php")
    Call<LoginResponse> deletePasien(@retrofit2.http.Query("id") String pasienId);

    @GET("pasien_view_admin.php?format=json")
    Call<java.util.List<PatientRequest>> getPasien();

    @POST("data_psikolog.php")
    Call<LoginResponse> insertPsikolog(@Body PsikologRequest psikologRequest);

    @POST("update_psikolog.php")
    Call<LoginResponse> updatePsikolog(@Body PsikologRequest psikologRequest);

    @GET("delete_psikolog.php")
    Call<LoginResponse> deletePsikolog(@retrofit2.http.Query("id") String psikologId);

    @GET("psikolog_view_admin.php?format=json")
    Call<java.util.List<PsikologRequest>> getPsikolog();

    @POST("data_booking.php")
    Call<LoginResponse> insertKonsultasi(@Body KonsultasiRequest konsultasiRequest);

    @POST("update_booking.php")
    Call<LoginResponse> updateBooking(@Body KonsultasiRequest konsultasiRequest);

    @GET("delete_booking.php")
    Call<LoginResponse> deleteBooking(@retrofit2.http.Query("id") String konsultasiId);

    @GET("get_booking_list.php")
    Call<java.util.List<KonsultasiRequest>> getKonsultasi();

    @GET("get_booking_view.php")
    Call<java.util.List<KonsultasiRequest>> getBookingForNotes();

    @POST("update_booking_notes.php")
    Call<LoginResponse> updateCatatan(@Body KonsultasiRequest konsultasiRequest);

    @GET("get_catatan_list.php")
    Call<java.util.List<KonsultasiRequest>> getCatatanList();

    @GET("finalisasi_booking.php")
    Call<LoginResponse> finalisasiBooking(@retrofit2.http.Query("id") String konsultasiId);

    @GET("get_invoice_list.php")
    Call<java.util.List<InvoiceRequest>> getInvoiceList();

    @GET("bayar_invoice.php")
    Call<LoginResponse> bayarInvoice(@retrofit2.http.Query("id") int invoiceId);
}