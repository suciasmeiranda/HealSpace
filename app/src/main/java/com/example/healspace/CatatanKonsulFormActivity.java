package com.example.healspace;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.KonsultasiRequest;
import com.example.healspace.api.LoginResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatatanKonsulFormActivity extends AppCompatActivity {

    private AutoCompleteTextView acJadwal;
    private EditText etDiagnosis, etRekomendasi;
    private Button btnSimpan;
    private List<KonsultasiRequest> jadwalList = new ArrayList<>();
    private KonsultasiRequest selectedJadwal;
    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catatan_konsul_form);

        initViews();
        loadJadwal();

        isEdit = getIntent().getBooleanExtra("IS_EDIT", false);
        if (isEdit) {
            setupEditMode();
        }

        btnSimpan.setOnClickListener(v -> {
            if (etDiagnosis.getText().toString().isEmpty()) {
                etDiagnosis.setError("Wajib diisi");
            } else if (selectedJadwal == null && !isEdit) {
                Toast.makeText(this, "Pilih sesi dari daftar yang muncul", Toast.LENGTH_SHORT).show();
            } else {
                saveData();
            }
        });
    }

    private void initViews() {
        acJadwal = findViewById(R.id.ac_jadwal_catatan); 
        etDiagnosis = findViewById(R.id.et_diagnosis);
        etRekomendasi = findViewById(R.id.et_rekomendasi);
        btnSimpan = findViewById(R.id.btn_simpan_catatan);
        
        // Update UI Label secara dinamis
        TextView tvLabel = findViewById(R.id.tv_form_title_label);
        if (tvLabel != null) tvLabel.setText("Cari Sesi Konsultasi (Ketik Nama Pasien)*");
    }

    private void setupEditMode() {
        selectedJadwal = (KonsultasiRequest) getIntent().getSerializableExtra("CATATAN_DATA");
        if (selectedJadwal != null) {
            acJadwal.setText(selectedJadwal.getNamaPasien() + " (" + selectedJadwal.getPasienId() + ")", false);
            acJadwal.setEnabled(false); // ID Sesi tidak boleh diubah saat edit
            etDiagnosis.setText(selectedJadwal.getDiagnosis());
            etRekomendasi.setText(selectedJadwal.getRekomendasi());
            btnSimpan.setText("Update Catatan");
        }
    }

    private void loadJadwal() {
        ApiClient.getApiService().getBookingForNotes().enqueue(new Callback<List<KonsultasiRequest>>() {
            @Override
            public void onResponse(Call<List<KonsultasiRequest>> call, Response<List<KonsultasiRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    jadwalList = response.body();
                    List<String> displayList = new ArrayList<>();
                    
                    for (KonsultasiRequest k : jadwalList) {
                        String info = k.getNamaPasien() + " (" + k.getPasienId() + ") - " + k.getTanggalKonsul();
                        displayList.add(info);
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(CatatanKonsulFormActivity.this, 
                            android.R.layout.simple_dropdown_item_1line, displayList);
                    acJadwal.setAdapter(adapter);

                    acJadwal.setOnItemClickListener((parent, view, position, id) -> {
                        String selected = (String) parent.getItemAtPosition(position);
                        for (KonsultasiRequest k : jadwalList) {
                            String infoMatch = k.getNamaPasien() + " (" + k.getPasienId() + ") - " + k.getTanggalKonsul();
                            if (infoMatch.equals(selected)) {
                                selectedJadwal = k;
                                break;
                            }
                        }
                    });
                } else {
                    Log.e("CatatanForm", "Response Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<KonsultasiRequest>> call, Throwable t) {
                Log.e("CatatanForm", "Network Error: " + t.getMessage());
                // Jangan munculkan Toast error jika sedang mode Edit agar tidak membingungkan
                if (!isEdit) {
                    Toast.makeText(CatatanKonsulFormActivity.this, "Gagal memuat jadwal booking", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void saveData() {
        if (selectedJadwal == null) return;

        String kId = selectedJadwal.getKonsultasiId();
        String diag = etDiagnosis.getText().toString();
        String rekom = etRekomendasi.getText().toString();

        KonsultasiRequest request = new KonsultasiRequest(kId, diag, rekom);

        ApiClient.getApiService().updateCatatan(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        String msg = isEdit ? "Catatan berhasil diperbarui!" : "Catatan berhasil disimpan!";
                        Toast.makeText(CatatanKonsulFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        // Tampilkan pesan error asli dari PHP
                        Toast.makeText(CatatanKonsulFormActivity.this, "Gagal: " + response.body().getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(CatatanKonsulFormActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(CatatanKonsulFormActivity.this, "Kesalahan jaringan", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
