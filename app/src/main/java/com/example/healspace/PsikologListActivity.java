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
import com.example.healspace.api.PsikologRequest;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsikologListActivity extends AppCompatActivity {

    private RecyclerView rvPsikolog;
    private PsikologAdapter adapter;
    private List<PsikologRequest> psikologList = new ArrayList<>();
    private Button btnTambah;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psikolog_list);

        rvPsikolog = findViewById(R.id.rv_psikolog);
        btnTambah = findViewById(R.id.btn_tambah_psikolog);

        rvPsikolog.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PsikologAdapter(psikologList);
        rvPsikolog.setAdapter(adapter);

        SearchView svSearch = findViewById(R.id.sv_search_psikolog);
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        btnTambah.setOnClickListener(v -> {
            Intent intent = new Intent(this, PsikologFormActivity.class);
            startActivity(intent);
        });

        loadData();
    }

    private void loadData() {
        ApiClient.getApiService().getPsikolog().enqueue(new Callback<List<PsikologRequest>>() {
            @Override
            public void onResponse(Call<List<PsikologRequest>> call, Response<List<PsikologRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    psikologList = response.body();
                    adapter.updateData(psikologList);
                } else {
                    Toast.makeText(PsikologListActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<PsikologRequest>> call, Throwable t) {
                Log.e("PsikologList", "Error: " + t.getMessage());
                Toast.makeText(PsikologListActivity.this, "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
