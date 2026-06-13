package com.example.healspace;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.example.healspace.api.PatientRequest;
import com.example.healspace.api.PsikologRequest;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KonsultasiFormActivity extends AppCompatActivity {

    private EditText etKonsultasiId, etKeluhan;
    private AutoCompleteTextView acPasien, acPsikolog;
    private TextView tvTanggal, tvJam, tvJadwalInfo;
    private Button btnSimpan;
    private boolean isEdit = false;

    private List<PatientRequest> patientList = new ArrayList<>();
    private List<PsikologRequest> psikologList = new ArrayList<>();
    
    private PatientRequest selectedPatient;
    private PsikologRequest selectedPsikolog;
    private String selectedDbDate = "";
    private int selectedDayOfWeek = -1;
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_konsultasi_form);

        initViews();
        loadSpinners();

        isEdit = getIntent().getBooleanExtra("IS_EDIT", false);
        if (isEdit) {
            setupEditMode();
        } else {
            generateAutoId();
        }

        tvTanggal.setOnClickListener(v -> showDatePicker());
        tvJam.setOnClickListener(v -> showTimePicker());

        btnSimpan.setOnClickListener(v -> {
            if (validateForm()) {
                saveData();
            }
        });
    }

    private void setupEditMode() {
        KonsultasiRequest booking = (KonsultasiRequest) getIntent().getSerializableExtra("BOOKING_DATA");
        if (booking != null) {
            etKonsultasiId.setText(booking.getKonsultasiId());
            tvTanggal.setText(booking.getTanggalKonsul());
            selectedDbDate = booking.getTanggalKonsul();
            
            tvJam.setText(booking.getJamKonsul());
            selectedTime = booking.getJamKonsul();
            
            etKeluhan.setText(booking.getKeluhan());
            
            // Set Selection for Pasien & Psikolog will be handled in loadSpinners callbacks
            btnSimpan.setText("Update Booking");
        }
    }

    private void initViews() {
        etKonsultasiId = findViewById(R.id.et_konsultasi_id);
        acPasien = findViewById(R.id.ac_pasien);
        acPsikolog = findViewById(R.id.ac_psikolog);
        tvTanggal = findViewById(R.id.tv_tanggal_konsul);
        tvJam = findViewById(R.id.tv_jam_konsul);
        tvJadwalInfo = findViewById(R.id.tv_jadwal_psikolog_info);
        etKeluhan = findViewById(R.id.et_keluhan);
        btnSimpan = findViewById(R.id.btn_simpan_konsultasi);
    }

    private void generateAutoId() {
        String timePart = new java.text.SimpleDateFormat("HHmmss", Locale.getDefault()).format(new java.util.Date());
        etKonsultasiId.setText("KONS" + timePart);
    }

    private void loadSpinners() {
        // Load Pasien
        ApiClient.getApiService().getPasien().enqueue(new Callback<List<PatientRequest>>() {
            @Override
            public void onResponse(Call<List<PatientRequest>> call, Response<List<PatientRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    patientList = response.body();
                    List<String> names = new ArrayList<>();
                    for (PatientRequest p : patientList) {
                        names.add(p.getNama() + " (" + p.getPasienId() + ")");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(KonsultasiFormActivity.this, android.R.layout.simple_dropdown_item_1line, names);
                    acPasien.setAdapter(adapter);
                    
                    acPasien.setOnItemClickListener((parent, view, position, id) -> {
                        String selectedName = (String) parent.getItemAtPosition(position);
                        for (PatientRequest p : patientList) {
                            if ((p.getNama() + " (" + p.getPasienId() + ")").equals(selectedName)) {
                                selectedPatient = p;
                                break;
                            }
                        }
                    });

                    // Set value if editing
                    if (isEdit) {
                        KonsultasiRequest booking = (KonsultasiRequest) getIntent().getSerializableExtra("BOOKING_DATA");
                        if (booking != null) {
                            for (PatientRequest p : patientList) {
                                if (p.getPasienId().equals(booking.getPasienId())) {
                                    selectedPatient = p;
                                    acPasien.setText(p.getNama() + " (" + p.getPasienId() + ")", false);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<List<PatientRequest>> call, Throwable t) {
                Toast.makeText(KonsultasiFormActivity.this, "Gagal memuat data pasien", Toast.LENGTH_SHORT).show();
            }
        });

        // Load Psikolog
        ApiClient.getApiService().getPsikolog().enqueue(new Callback<List<PsikologRequest>>() {
            @Override
            public void onResponse(Call<List<PsikologRequest>> call, Response<List<PsikologRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    psikologList = response.body();
                    List<String> names = new ArrayList<>();
                    for (PsikologRequest p : psikologList) {
                        names.add(p.getNama() + " (" + p.getPsikologId() + ")");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(KonsultasiFormActivity.this, android.R.layout.simple_dropdown_item_1line, names);
                    acPsikolog.setAdapter(adapter);

                    acPsikolog.setOnItemClickListener((parent, view, position, id) -> {
                        String selectedName = (String) parent.getItemAtPosition(position);
                        for (PsikologRequest p : psikologList) {
                            if ((p.getNama() + " (" + p.getPsikologId() + ")").equals(selectedName)) {
                                selectedPsikolog = p;
                                if (tvJadwalInfo != null) {
                                    tvJadwalInfo.setText("Jadwal: " + p.getJadwalKunjungan());
                                    tvJadwalInfo.setVisibility(View.VISIBLE);
                                }
                                break;
                            }
                        }
                    });

                    // Set value if editing
                    if (isEdit) {
                        KonsultasiRequest booking = (KonsultasiRequest) getIntent().getSerializableExtra("BOOKING_DATA");
                        if (booking != null) {
                            for (PsikologRequest p : psikologList) {
                                if (p.getPsikologId().equals(booking.getPsikologId())) {
                                    selectedPsikolog = p;
                                    acPsikolog.setText(p.getNama() + " (" + p.getPsikologId() + ")", false);
                                    if (tvJadwalInfo != null) {
                                        tvJadwalInfo.setText("Jadwal: " + p.getJadwalKunjungan());
                                        tvJadwalInfo.setVisibility(View.VISIBLE);
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<List<PsikologRequest>> call, Throwable t) {
                Toast.makeText(KonsultasiFormActivity.this, "Gagal memuat data psikolog", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDbDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, (month + 1), dayOfMonth);
            
            Calendar selectedCal = Calendar.getInstance();
            selectedCal.set(year, month, dayOfMonth);
            selectedDayOfWeek = selectedCal.get(Calendar.DAY_OF_WEEK);
            
            tvTanggal.setText(selectedDbDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            tvJam.setText(selectedTime);
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private boolean validateForm() {
        if (selectedPatient == null) {
            Toast.makeText(this, "Pilih pasien dari daftar yang muncul", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedPsikolog == null) {
            Toast.makeText(this, "Pilih psikolog dari daftar yang muncul", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedDbDate.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Pilih jam", Toast.LENGTH_SHORT).show();
            return false;
        }

        // VALIDASI JADWAL PSIKOLOG
        return isWithinPsikologSchedule();
    }

    private boolean isWithinPsikologSchedule() {
        String jadwal = selectedPsikolog.getJadwalKunjungan();
        try {
            // 1. Validasi Hari
            String hariPart = jadwal.substring(0, jadwal.indexOf(" (")).trim();
            boolean dayMatch = false;
            
            String[] daftarHari = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
            
            if (hariPart.contains(" - ")) {
                String[] h = hariPart.split(" - ");
                int startDay = getDayIndex(h[0], daftarHari);
                int endDay = getDayIndex(h[1], daftarHari);
                
                if (startDay <= endDay) {
                    if (selectedDayOfWeek >= startDay && selectedDayOfWeek <= endDay) dayMatch = true;
                } else { 
                    if (selectedDayOfWeek >= startDay || selectedDayOfWeek <= endDay) dayMatch = true;
                }
            } else {
                int targetDay = getDayIndex(hariPart, daftarHari);
                if (selectedDayOfWeek == targetDay) dayMatch = true;
            }

            if (!dayMatch) {
                Toast.makeText(this, "Maaf, Psikolog tidak praktek di hari tersebut", Toast.LENGTH_LONG).show();
                return false;
            }

            // 2. Validasi Jam
            String timePart = jadwal.substring(jadwal.indexOf("(") + 1, jadwal.indexOf(")")).trim();
            String[] t = timePart.split(" - ");
            
            if (selectedTime.compareTo(t[0]) < 0 || selectedTime.compareTo(t[1]) > 0) {
                Toast.makeText(this, "Pilih jam antara " + timePart, Toast.LENGTH_LONG).show();
                return false;
            }

        } catch (Exception e) {
            Log.e("BookingValidation", "Error parsing: " + e.getMessage());
        }
        return true;
    }

    private int getDayIndex(String namaHari, String[] daftar) {
        for (int i = 0; i < daftar.length; i++) {
            if (daftar[i].equalsIgnoreCase(namaHari)) return i + 1;
        }
        return -1;
    }

    private void saveData() {
        String id = etKonsultasiId.getText().toString();
        String pId = selectedPatient.getPasienId();
        String psId = selectedPsikolog.getPsikologId();
        String tgl = selectedDbDate;
        String jam = selectedTime;
        String kel = etKeluhan.getText().toString();

        KonsultasiRequest request = new KonsultasiRequest(id, pId, psId, tgl, jam, kel);

        Call<LoginResponse> call;
        if (isEdit) {
            call = ApiClient.getApiService().updateBooking(request);
        } else {
            call = ApiClient.getApiService().insertKonsultasi(request);
        }

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String msg = isEdit ? "Booking Berhasil Diupdate!" : "Booking Berhasil Dibuat!";
                    Toast.makeText(KonsultasiFormActivity.this, msg, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(KonsultasiFormActivity.this, "Gagal memproses booking", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(KonsultasiFormActivity.this, "Kesalahan jaringan", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
