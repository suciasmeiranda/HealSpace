package com.example.healspace;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.LoginResponse;
import com.example.healspace.api.PsikologRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PsikologAdapter extends RecyclerView.Adapter<PsikologAdapter.PsikologViewHolder> {

    private List<PsikologRequest> psikologList;
    private List<PsikologRequest> psikologListFull;

    public PsikologAdapter(List<PsikologRequest> psikologList) {
        this.psikologList = psikologList;
        this.psikologListFull = new ArrayList<>(psikologList);
    }

    public void updateData(List<PsikologRequest> newList) {
        this.psikologList = newList;
        this.psikologListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<PsikologRequest> filteredList = new ArrayList<>();
        for (PsikologRequest item : psikologListFull) {
            if (item.getNama().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        psikologList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PsikologViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_psikolog, parent, false);
        return new PsikologViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PsikologViewHolder holder, int position) {
        PsikologRequest psikolog = psikologList.get(position);
        holder.tvId.setText(psikolog.getPsikologId());
        holder.tvNama.setText(psikolog.getNama());
        holder.tvSpesialisasi.setText(psikolog.getSpesialisasi());
        holder.tvHarga.setText(String.format(Locale.getDefault(), "Rp %,d / Kunjungan", psikolog.getHargaPerKunjungan()));
        holder.tvJadwal.setText(psikolog.getJadwalKunjungan());

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PsikologFormActivity.class);
            intent.putExtra("IS_EDIT", true);
            intent.putExtra("PSIKOLOG_DATA", psikolog);
            v.getContext().startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Hapus Data")
                    .setMessage("Hapus data psikolog " + psikolog.getNama() + "?")
                    .setPositiveButton("Ya", (dialog, which) -> deletePsikolog(v, psikolog, position))
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void deletePsikolog(View v, PsikologRequest psikolog, int position) {
        ApiClient.getApiService().deletePsikolog(psikolog.getPsikologId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                    psikologList.remove(position);
                    psikologListFull.remove(psikolog);
                    notifyItemRemoved(position);
                } else {
                    Toast.makeText(v.getContext(), "Gagal menghapus data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(v.getContext(), "Kesalahan jaringan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return psikologList.size();
    }

    static class PsikologViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvNama, tvSpesialisasi, tvHarga, tvJadwal;
        View btnEdit, btnDelete;

        public PsikologViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_psikolog_id);
            tvNama = itemView.findViewById(R.id.tv_nama_psikolog);
            tvSpesialisasi = itemView.findViewById(R.id.tv_spesialisasi);
            tvHarga = itemView.findViewById(R.id.tv_harga);
            tvJadwal = itemView.findViewById(R.id.tv_jadwal);
            btnEdit = itemView.findViewById(R.id.btn_edit_psikolog);
            btnDelete = itemView.findViewById(R.id.btn_delete_psikolog);
        }
    }
}
