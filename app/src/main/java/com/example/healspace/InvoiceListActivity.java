package com.example.healspace;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.healspace.api.ApiClient;
import com.example.healspace.api.InvoiceRequest;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InvoiceListActivity extends AppCompatActivity {

    private RecyclerView rvInvoice;
    private InvoiceAdapter adapter;
    private final List<InvoiceRequest> invoiceList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_list);

        rvInvoice = findViewById(R.id.rv_invoice);
        rvInvoice.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InvoiceAdapter(invoiceList);
        rvInvoice.setAdapter(adapter);

        SearchView svSearch = findViewById(R.id.sv_search_invoice);
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        loadInvoices();
    }

    private void loadInvoices() {
        ApiClient.getApiService().getInvoiceList().enqueue(new Callback<List<InvoiceRequest>>() {
            @Override
            public void onResponse(Call<List<InvoiceRequest>> call, Response<List<InvoiceRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    invoiceList.clear();
                    invoiceList.addAll(response.body());
                    adapter.updateData(invoiceList);
                }
            }
            @Override
            public void onFailure(Call<List<InvoiceRequest>> call, Throwable t) {
                Log.e("InvoiceList", "Error: " + t.getMessage());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInvoices();
    }
}
