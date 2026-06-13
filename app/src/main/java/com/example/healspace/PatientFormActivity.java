package com.example.healspace;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.LoginResponse;
import com.example.healspace.api.PatientRequest;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientFormActivity extends AppCompatActivity {

    private EditText etPasienId, etNamaLengkap, etTanggalLahir, etEmail;
    private RadioGroup rgJenisKelamin;
    private Button btnSimpan;
    private boolean isEdit = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_form);

        initViews();
        
        isEdit = getIntent().getBooleanExtra("IS_EDIT", false);
        if (isEdit) {
            setupEditMode();
        } else {
            generateAutoPatientId();
        }

        etTanggalLahir.setOnClickListener(v -> showDatePicker());
        btnSimpan.setOnClickListener(v -> {
            if (validateForm()) {
                savePatientData();
            }
        });
    }

    private void setupEditMode() {
        PatientRequest patient = (PatientRequest) getIntent().getSerializableExtra("PATIENT_DATA");
        if (patient != null) {
            etPasienId.setText(patient.getPasienId());
            etNamaLengkap.setText(patient.getNama());
            etEmail.setText(patient.getEmail());
            
            // Set Tanggal Lahir (Display)
            etTanggalLahir.setText(patient.getTanggalLahir());
            // Set Tanggal Lahir (Tag untuk DB)
            etTanggalLahir.setTag(patient.getTanggalLahir());
            
            if ("p".equalsIgnoreCase(patient.getJenisKelamin())) {
                rgJenisKelamin.check(R.id.rb_perempuan);
            } else {
                rgJenisKelamin.check(R.id.rb_laki);
            }
            
            btnSimpan.setText("Update Data");
        }
    }

    private void initViews() {
        etPasienId = findViewById(R.id.et_pasien_id);
        etNamaLengkap = findViewById(R.id.et_nama_lengkap);
        rgJenisKelamin = findViewById(R.id.rg_jenis_kelamin);
        etTanggalLahir = findViewById(R.id.et_tanggal_lahir);
        etEmail = findViewById(R.id.et_email);
        btnSimpan = findViewById(R.id.btn_simpan);
    }

    private void generateAutoPatientId() {
        // Database VARCHAR(10), jadi kita pakai format pendek: PSXXXXXX
        // Contoh: PS235959 (PS + JamMenitDetik)
        String timePart = new java.text.SimpleDateFormat("HHmmss", Locale.getDefault()).format(new java.util.Date());
        String autoId = "PS" + timePart;
        etPasienId.setText(autoId);
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    // Tampilan: DD/MM/YYYY
                    String displayDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (month + 1), year);
                    etTanggalLahir.setText(displayDate);
                    
                    // Database: YYYY-MM-DD
                    String dbDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, (month + 1), dayOfMonth);
                    etTanggalLahir.setTag(dbDate);
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void savePatientData() {
        String pasienId = etPasienId.getText().toString();
        String userId = getIntent().getStringExtra("USER_ID");
        String nama = etNamaLengkap.getText().toString();
        String email = etEmail.getText().toString();
        String tglLahir = etTanggalLahir.getTag() != null ? etTanggalLahir.getTag().toString() : "";

        String jenKel = (rgJenisKelamin.getCheckedRadioButtonId() == R.id.rb_perempuan) ? "p" : "l";

        PatientRequest request = new PatientRequest(pasienId, userId, nama, jenKel, tglLahir, email);
        
        Call<LoginResponse> call;
        if (isEdit) {
            call = ApiClient.getApiService().updatePasien(request);
        } else {
            call = ApiClient.getApiService().insertPasien(request);
        }

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        String msg = isEdit ? "Data Berhasil Diupdate!" : "Data Berhasil Disimpan!";
                        Toast.makeText(PatientFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(PatientFormActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    handleServerError(response);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("PatientForm", "Network Error: " + t.getMessage());
                Toast.makeText(PatientFormActivity.this, "Koneksi Gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleServerError(Response<LoginResponse> response) {
        try {
            String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown Error";
            Log.e("PatientForm", "Server Error: " + response.code() + " - " + errorBody);
            Toast.makeText(this, "Server Error (" + response.code() + "): Cek Logcat", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean validateForm() {
        if (etNamaLengkap.getText().toString().trim().isEmpty()) {
            etNamaLengkap.setError("Nama wajib diisi");
            return false;
        }
        if (etTanggalLahir.getText().toString().isEmpty()) {
            etTanggalLahir.setError("Pilih tanggal lahir");
            return false;
        }
        if (etEmail.getText().toString().trim().isEmpty()) {
            etEmail.setError("Email wajib diisi");
            return false;
        }
        return true;
    }
}
