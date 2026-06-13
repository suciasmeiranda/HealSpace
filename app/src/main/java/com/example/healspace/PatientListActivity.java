package com.example.healspace;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.healspace.api.ApiClient;
import com.example.healspace.api.PatientRequest;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientListActivity extends AppCompatActivity {

    private RecyclerView rvPasien;
    private PatientAdapter adapter;
    private List<PatientRequest> patientList = new ArrayList<>();
    private Button btnTambahData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        rvPasien = findViewById(R.id.rv_pasien);
        btnTambahData = findViewById(R.id.btn_tambah_data);

        rvPasien.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PatientAdapter(patientList);
        rvPasien.setAdapter(adapter);

        SearchView svSearch = findViewById(R.id.sv_search_pasien);
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        btnTambahData.setOnClickListener(v -> {
            Intent intent = new Intent(PatientListActivity.this, PatientFormActivity.class);
            intent.putExtra("USER_ID", getIntent().getStringExtra("USER_ID"));
            startActivity(intent);
        });

        loadPatientData();
    }

    private void loadPatientData() {
        ApiClient.getApiService().getPasien().enqueue(new Callback<List<PatientRequest>>() {
            @Override
            public void onResponse(Call<List<PatientRequest>> call, Response<List<PatientRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    patientList = response.body();
                    adapter.updateData(patientList);
                } else {
                    Toast.makeText(PatientListActivity.this, "Gagal mengambil data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<PatientRequest>> call, Throwable t) {
                Log.e("PatientList", "Error: " + t.getMessage());
                Toast.makeText(PatientListActivity.this, "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPatientData();
    }
}
