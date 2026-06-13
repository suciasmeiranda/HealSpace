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

public class BookingListActivity extends AppCompatActivity {

    private RecyclerView rvBooking;
    private BookingAdapter adapter;
    private final List<KonsultasiRequest> bookingList = new ArrayList<>();
    private Button btnTambah;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);

        rvBooking = findViewById(R.id.rv_booking);
        btnTambah = findViewById(R.id.btn_tambah_booking);

        rvBooking.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(bookingList);
        rvBooking.setAdapter(adapter);

        btnTambah.setOnClickListener(v -> {
            Intent intent = new Intent(this, KonsultasiFormActivity.class);
            startActivity(intent);
        });

        SearchView svSearch = findViewById(R.id.sv_search_booking);
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        loadBookings();
    }

    private void loadBookings() {
        ApiClient.getApiService().getKonsultasi().enqueue(new Callback<List<KonsultasiRequest>>() {
            @Override
            public void onResponse(Call<List<KonsultasiRequest>> call, Response<List<KonsultasiRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bookingList.clear();
                    bookingList.addAll(response.body());
                    adapter.updateData(bookingList);
                } else {
                    Toast.makeText(BookingListActivity.this, "Gagal mengambil data booking", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<KonsultasiRequest>> call, Throwable t) {
                Log.e("BookingList", "Error: " + t.getMessage());
                Toast.makeText(BookingListActivity.this, "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }
}
