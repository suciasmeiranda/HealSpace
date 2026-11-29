package com.example.healspace;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.InvoiceRequest;
import com.example.healspace.api.LoginResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    private List<InvoiceRequest> invoiceList;
    private List<InvoiceRequest> invoiceListFull;

    public InvoiceAdapter(List<InvoiceRequest> invoiceList) {
        this.invoiceList = invoiceList;
        this.invoiceListFull = new ArrayList<>(invoiceList);
    }

    public void updateData(List<InvoiceRequest> newList) {
        this.invoiceList = newList;
        this.invoiceListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        invoiceList.clear();
        if (query.isEmpty()) {
            invoiceList.addAll(invoiceListFull);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (InvoiceRequest item : invoiceListFull) {
                if ((item.getNamaPasien() != null && item.getNamaPasien().toLowerCase().contains(filterPattern)) ||
                    (String.valueOf(item.getInvoiceId())).contains(filterPattern) ||
                    (item.getStatusBayar() != null && item.getStatusBayar().toLowerCase().contains(filterPattern))) {
                    invoiceList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        InvoiceRequest item = invoiceList.get(position);
        
        holder.tvId.setText("INV #" + item.getInvoiceId());
        holder.tvNamaPasien.setText(item.getNamaPasien());
        holder.tvTotal.setText("Total: Rp " + String.format(Locale.getDefault(), "%,d", item.getTotalBayar()));
        holder.tvTanggal.setText("Tanggal: " + item.getTanggalKonsul());
        
        String status = item.getStatusBayar();
        holder.tvStatus.setText(status.toUpperCase());
        
        if ("lunas".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.layoutContainer.setBackgroundColor(Color.parseColor("#E8F5E9")); // Hijau Muda
            holder.btnLunas.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"));
            holder.layoutContainer.setBackgroundColor(Color.parseColor("#FFEBEE")); // Merah Muda
            holder.btnLunas.setVisibility(View.VISIBLE);
        }

        holder.btnDetail.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), InvoiceDetailActivity.class);
            intent.putExtra("INVOICE_DATA", item);
            v.getContext().startActivity(intent);
        });

        holder.btnLunas.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Konfirmasi Pembayaran")
                    .setMessage("Tandai invoice ini sebagai LUNAS?")
                    .setPositiveButton("Ya, Lunas", (dialog, which) -> markAsPaid(v, item, position))
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void markAsPaid(View v, InvoiceRequest item, int position) {
        ApiClient.getApiService().bayarInvoice(item.getInvoiceId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show();
                    // Update status locally
                    item.setStatusBayar("lunas");
                    notifyItemChanged(position);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(v.getContext(), "Koneksi Gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() { return invoiceList.size(); }

    static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvStatus, tvNamaPasien, tvTotal, tvTanggal;
        View btnDetail, btnLunas, layoutContainer;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_invoice_id);
            tvStatus = itemView.findViewById(R.id.tv_status_invoice);
            tvNamaPasien = itemView.findViewById(R.id.tv_nama_pasien_invoice);
            tvTotal = itemView.findViewById(R.id.tv_total_bayar);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal_invoice);
            btnDetail = itemView.findViewById(R.id.btn_detail_invoice);
            btnLunas = itemView.findViewById(R.id.btn_lunas_invoice);
            layoutContainer = itemView.findViewById(R.id.layout_invoice_container);
        }
    }
}
