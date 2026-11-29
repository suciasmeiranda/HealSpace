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
import com.example.healspace.api.KonsultasiRequest;
import com.example.healspace.api.LoginResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatatanAdapter extends RecyclerView.Adapter<CatatanAdapter.CatatanViewHolder> {

    private List<KonsultasiRequest> catatanList;
    private final List<KonsultasiRequest> catatanListFull;

    public CatatanAdapter(List<KonsultasiRequest> catatanList) {
        this.catatanList = catatanList;
        this.catatanListFull = new ArrayList<>(catatanList);
    }

    public void updateData(List<KonsultasiRequest> newList) {
        this.catatanList = newList;
        this.catatanListFull.clear();
        if (newList != null) {
            this.catatanListFull.addAll(newList);
        }
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<KonsultasiRequest> filteredList = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            filteredList.addAll(catatanListFull);
        } else {
            String query = text.toLowerCase().trim();
            for (KonsultasiRequest item : catatanListFull) {
                if ((item.getNamaPasien() != null && item.getNamaPasien().toLowerCase().contains(query)) ||
                    (item.getPasienId() != null && item.getPasienId().toLowerCase().contains(query)) ||
                    (item.getDiagnosis() != null && item.getDiagnosis().toLowerCase().contains(query))) {
                    filteredList.add(item);
                }
            }
        }
        catatanList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CatatanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_catatan, parent, false);
        return new CatatanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CatatanViewHolder holder, int position) {
        KonsultasiRequest item = catatanList.get(position);
        holder.tvPasienId.setText(item.getPasienId());
        holder.tvTanggal.setText(item.getTanggalKonsul());
        holder.tvNamaPasien.setText(item.getNamaPasien());
        holder.tvNamaPsikolog.setText("Dokter: " + item.getNamaPsikolog());
        holder.tvDiagnosis.setText(item.getDiagnosis());

        // LOGIKA VISUAL: HIJAU (PROSES) VS MERAH (SELESAI)
        if ("selesai".equalsIgnoreCase(item.getStatus())) {
            holder.layoutContainer.setBackgroundColor(Color.parseColor("#FFEBEE")); // Merah Muda Lembut
            holder.tvStatusBadge.setVisibility(View.VISIBLE);
            holder.btnSelesai.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.layoutContainer.setBackgroundColor(Color.parseColor("#E8F5E9")); // Hijau Muda Lembut
            holder.tvStatusBadge.setVisibility(View.GONE);
            holder.btnSelesai.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
        }

        holder.btnSelesai.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Finalisasi")
                    .setMessage("Selesaikan sesi ini dan terbitkan invoice?")
                    .setPositiveButton("Ya, Selesai", (dialog, which) -> finalisasiSesi(v, item, position))
                    .setNegativeButton("Batal", null)
                    .show();
        });

        holder.btnDetail.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CatatanDetailActivity.class);
            intent.putExtra("CATATAN_DATA", item);
            v.getContext().startActivity(intent);
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CatatanKonsulFormActivity.class);
            intent.putExtra("IS_EDIT", true);
            intent.putExtra("CATATAN_DATA", item);
            v.getContext().startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Hapus Catatan")
                    .setMessage("Hapus rekam medis pasien " + item.getNamaPasien() + "?")
                    .setPositiveButton("Ya", (dialog, which) -> deleteCatatan(v, item, position))
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void deleteCatatan(View v, KonsultasiRequest item, int position) {
        ApiClient.getApiService().deleteBooking(item.getKonsultasiId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show();
                    catatanList.remove(position);
                    notifyItemRemoved(position);
                }
            }
            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(v.getContext(), "Kesalahan jaringan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void finalisasiSesi(View v, KonsultasiRequest item, int position) {
        ApiClient.getApiService().finalisasiBooking(item.getKonsultasiId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Sesi Selesai! Invoice telah terbit.", Toast.LENGTH_SHORT).show();
                    item.setStatus("selesai");
                    notifyItemChanged(position);
                }
            }
            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(v.getContext(), "Kesalahan jaringan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() { return catatanList.size(); }

    static class CatatanViewHolder extends RecyclerView.ViewHolder {
        TextView tvPasienId, tvTanggal, tvNamaPasien, tvNamaPsikolog, tvDiagnosis, tvStatusBadge;
        View btnDetail, btnEdit, btnDelete, btnSelesai, layoutContainer;

        public CatatanViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPasienId = itemView.findViewById(R.id.tv_catatan_pasien_id);
            tvTanggal = itemView.findViewById(R.id.tv_catatan_tgl);
            tvNamaPasien = itemView.findViewById(R.id.tv_catatan_nama_pasien);
            tvNamaPsikolog = itemView.findViewById(R.id.tv_catatan_nama_psikolog);
            tvDiagnosis = itemView.findViewById(R.id.tv_catatan_diagnosis);
            tvStatusBadge = itemView.findViewById(R.id.tv_catatan_status_badge);
            btnDetail = itemView.findViewById(R.id.btn_detail_catatan);
            btnEdit = itemView.findViewById(R.id.btn_edit_catatan);
            btnDelete = itemView.findViewById(R.id.btn_delete_catatan);
            btnSelesai = itemView.findViewById(R.id.btn_selesai_catatan);
            layoutContainer = itemView.findViewById(R.id.layout_catatan_container);
        }
    }
}
