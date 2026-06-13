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
import com.example.healspace.api.KonsultasiRequest;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatatanListActivity extends AppCompatActivity {

    private RecyclerView rvCatatan;
    private CatatanAdapter adapter;
    private List<KonsultasiRequest> catatanList = new ArrayList<>();
    private Button btnTambah;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catatan_list);

        rvCatatan = findViewById(R.id.rv_catatan);
        btnTambah = findViewById(R.id.btn_tambah_catatan);

        rvCatatan.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CatatanAdapter(catatanList);
        rvCatatan.setAdapter(adapter);

        btnTambah.setOnClickListener(v -> {
            Intent intent = new Intent(this, CatatanKonsulFormActivity.class);
            startActivity(intent);
        });

        SearchView svSearch = findViewById(R.id.sv_search_catatan);
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        loadCatatan();
    }

    private void loadCatatan() {
        ApiClient.getApiService().getCatatanList().enqueue(new Callback<List<KonsultasiRequest>>() {
            @Override
            public void onResponse(Call<List<KonsultasiRequest>> call, Response<List<KonsultasiRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    catatanList = response.body();
                    adapter.updateData(catatanList);
                }
            }
            @Override
            public void onFailure(Call<List<KonsultasiRequest>> call, Throwable t) {
                Log.e("CatatanList", "Error: " + t.getMessage());
                Toast.makeText(CatatanListActivity.this, "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCatatan();
    }
}
