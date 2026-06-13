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
import com.example.healspace.api.KonsultasiRequest;
import com.example.healspace.api.LoginResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<KonsultasiRequest> bookingList;
    private List<KonsultasiRequest> bookingListFull;

    public BookingAdapter(List<KonsultasiRequest> bookingList) {
        this.bookingList = bookingList;
        this.bookingListFull = new ArrayList<>(bookingList);
    }

    public void updateData(List<KonsultasiRequest> newList) {
        this.bookingList = newList;
        this.bookingListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<KonsultasiRequest> filteredList = new ArrayList<>();
        for (KonsultasiRequest item : bookingListFull) {
            if (item.getNamaPasien().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        bookingList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        KonsultasiRequest booking = bookingList.get(position);
        holder.tvId.setText(booking.getKonsultasiId());
        holder.tvStatus.setText(booking.getStatus() != null ? booking.getStatus() : "Booking");
        holder.tvNamaPasien.setText(booking.getNamaPasien());
        holder.tvNamaPsikolog.setText("Psikolog: " + booking.getNamaPsikolog());
        holder.tvTglJam.setText(booking.getTanggalKonsul() + " • " + booking.getJamKonsul());
        holder.tvKeluhan.setText("Keluhan: " + booking.getKeluhan());

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), KonsultasiFormActivity.class);
            intent.putExtra("IS_EDIT", true);
            intent.putExtra("BOOKING_DATA", booking);
            v.getContext().startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Hapus Booking")
                    .setMessage("Apakah Anda yakin ingin menghapus booking untuk " + booking.getNamaPasien() + "?")
                    .setPositiveButton("Ya", (dialog, which) -> deleteBooking(v, booking, position))
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void deleteBooking(View v, KonsultasiRequest booking, int position) {
        ApiClient.getApiService().deleteBooking(booking.getKonsultasiId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Booking berhasil dihapus", Toast.LENGTH_SHORT).show();
                    bookingList.remove(position);
                    bookingListFull.remove(booking);
                    notifyItemRemoved(position);
                } else {
                    Toast.makeText(v.getContext(), "Gagal menghapus booking", Toast.LENGTH_SHORT).show();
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
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvStatus, tvNamaPasien, tvNamaPsikolog, tvTglJam, tvKeluhan;
        View btnEdit, btnDelete;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_booking_id);
            tvStatus = itemView.findViewById(R.id.tv_status_booking);
            tvNamaPasien = itemView.findViewById(R.id.tv_nama_pasien_booking);
            tvNamaPsikolog = itemView.findViewById(R.id.tv_nama_psikolog_booking);
            tvTglJam = itemView.findViewById(R.id.tv_tgl_jam_booking);
            tvKeluhan = itemView.findViewById(R.id.tv_keluhan_booking);
            btnEdit = itemView.findViewById(R.id.btn_edit_booking);
            btnDelete = itemView.findViewById(R.id.btn_delete_booking);
        }
    }
}
