package com.example.healspace;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.LoginResponse;
import com.example.healspace.api.PsikologRequest;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsikologFormActivity extends AppCompatActivity {

    private EditText etPsikologId, etNama, etSpesialisasi, etHarga;
    private Spinner spHariMulai, spHariSelesai;
    private TextView tvJamMulai, tvJamSelesai, tvPreviewJadwal;
    private Button btnSimpan;
    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psikolog_form);

        initViews();
        setupDaySpinners();

        isEdit = getIntent().getBooleanExtra("IS_EDIT", false);
        if (isEdit) {
            setupEditMode();
        }

        tvJamMulai.setOnClickListener(v -> showTimePicker(tvJamMulai));
        tvJamSelesai.setOnClickListener(v -> showTimePicker(tvJamSelesai));

        btnSimpan.setOnClickListener(v -> {
            if (validateForm()) {
                savePsikologData();
            }
        });
    }

    private void setupDaySpinners() {
        String[] hari = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hari);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        
        spHariMulai.setAdapter(adapter);
        spHariSelesai.setAdapter(adapter);
    }

    private void showTimePicker(TextView target) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            target.setText(time);
            updatePreview();
        }, 9, 0, true);
        timePickerDialog.show();
    }

    private void updatePreview() {
        String dariHari = spHariMulai.getSelectedItem().toString();
        String sampaiHari = spHariSelesai.getSelectedItem().toString();
        String mulai = tvJamMulai.getText().toString();
        String selesai = tvJamSelesai.getText().toString();
        
        if (!mulai.isEmpty() && !selesai.isEmpty()) {
            String hariText = dariHari.equals(sampaiHari) ? dariHari : dariHari + " - " + sampaiHari;
            tvPreviewJadwal.setText("Preview: " + hariText + " (" + mulai + " - " + selesai + ")");
        }
    }

    private void initViews() {
        etPsikologId = findViewById(R.id.et_psikolog_id);
        etNama = findViewById(R.id.et_nama_psikolog);
        etSpesialisasi = findViewById(R.id.et_spesialisasi);
        etHarga = findViewById(R.id.et_harga);
        spHariMulai = findViewById(R.id.sp_hari_mulai);
        spHariSelesai = findViewById(R.id.sp_hari_selesai);
        tvJamMulai = findViewById(R.id.tv_jam_mulai);
        tvJamSelesai = findViewById(R.id.tv_jam_selesai);
        tvPreviewJadwal = findViewById(R.id.tv_preview_jadwal);
        btnSimpan = findViewById(R.id.btn_simpan_psikolog);
    }

    private void setupEditMode() {
        PsikologRequest psikolog = (PsikologRequest) getIntent().getSerializableExtra("PSIKOLOG_DATA");
        if (psikolog != null) {
            etPsikologId.setText(psikolog.getPsikologId());
            etPsikologId.setEnabled(false); // ID tidak boleh diubah saat edit
            etPsikologId.setAlpha(0.6f); 
            
            etNama.setText(psikolog.getNama());
            etSpesialisasi.setText(psikolog.getSpesialisasi());
            etHarga.setText(String.valueOf(psikolog.getHargaPerKunjungan()));
            
            // LOGIKA MEMECAH JADWAL (Restoring Day and Time)
            restoreJadwal(psikolog.getJadwalKunjungan());
            
            btnSimpan.setText("Update Data");
        }
    }

    private void restoreJadwal(String jadwal) {
        try {
            // Format: "Senin - Jumat (09:00 - 17:00)" atau "Senin (09:00 - 17:00)"
            if (jadwal != null && jadwal.contains("(") && jadwal.contains(")")) {
                // Ambil Hari
                String hariPart = jadwal.substring(0, jadwal.indexOf(" (")).trim();
                if (hariPart.contains(" - ")) {
                    String[] h = hariPart.split(" - ");
                    setSpinnerValue(spHariMulai, h[0]);
                    setSpinnerValue(spHariSelesai, h[1]);
                } else {
                    setSpinnerValue(spHariMulai, hariPart);
                    setSpinnerValue(spHariSelesai, hariPart);
                }

                // Ambil Jam
                String timePart = jadwal.substring(jadwal.indexOf("(") + 1, jadwal.indexOf(")")).trim();
                String[] t = timePart.split(" - ");
                tvJamMulai.setText(t[0]);
                tvJamSelesai.setText(t[1]);
                
                tvPreviewJadwal.setText("Preview: " + jadwal);
            }
        } catch (Exception e) {
            tvPreviewJadwal.setText("Jadwal: " + jadwal);
        }
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private boolean validateForm() {
        if (etPsikologId.getText().toString().trim().isEmpty()) {
            etPsikologId.setError("ID wajib diisi");
            return false;
        }
        if (etNama.getText().toString().trim().isEmpty()) {
            etNama.setError("Nama wajib diisi");
            return false;
        }
        if (etSpesialisasi.getText().toString().trim().isEmpty()) {
            etSpesialisasi.setError("Spesialisasi wajib diisi");
            return false;
        }
        if (etHarga.getText().toString().trim().isEmpty()) {
            etHarga.setError("Harga wajib diisi");
            return false;
        }
        if (tvJamMulai.getText().toString().isEmpty() || tvJamSelesai.getText().toString().isEmpty()) {
            Toast.makeText(this, "Tentukan jam mulai dan selesai", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void savePsikologData() {
        String id = etPsikologId.getText().toString();
        String nama = etNama.getText().toString();
        String spesialisasi = etSpesialisasi.getText().toString();
        int harga = Integer.parseInt(etHarga.getText().toString());
        
        // Gabungkan jadwal otomatis (Rentang Hari)
        String dariHari = spHariMulai.getSelectedItem().toString();
        String sampaiHari = spHariSelesai.getSelectedItem().toString();
        String hariText = dariHari.equals(sampaiHari) ? dariHari : dariHari + " - " + sampaiHari;
        
        String jadwal = hariText + " (" + 
                        tvJamMulai.getText().toString() + " - " + 
                        tvJamSelesai.getText().toString() + ")";

        PsikologRequest request = new PsikologRequest(id, nama, spesialisasi, harga, jadwal);

        Call<LoginResponse> call;
        if (isEdit) {
            call = ApiClient.getApiService().updatePsikolog(request);
        } else {
            call = ApiClient.getApiService().insertPsikolog(request);
        }

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        String msg = isEdit ? "Data Psikolog Berhasil Diupdate!" : "Data Psikolog Berhasil Disimpan!";
                        Toast.makeText(PsikologFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(PsikologFormActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    handleServerError(response);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("PsikologForm", "Network Error: " + t.getMessage());
                Toast.makeText(PsikologFormActivity.this, "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleServerError(Response<LoginResponse> response) {
        try {
            String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown Error";
            Log.e("PsikologForm", "Server Error: " + response.code() + " - " + errorBody);
            Toast.makeText(this, "Server Error (" + response.code() + "): Cek Logcat", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
