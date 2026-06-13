package com.example.healspace;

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
import com.example.healspace.api.PatientRequest;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.Intent;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<PatientRequest> patientList;
    private List<PatientRequest> patientListFull;

    public PatientAdapter(List<PatientRequest> patientList) {
        this.patientList = patientList;
        this.patientListFull = new ArrayList<>(patientList);
    }

    public void updateData(List<PatientRequest> newList) {
        this.patientList = newList;
        this.patientListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<PatientRequest> filteredList = new ArrayList<>();
        for (PatientRequest item : patientListFull) {
            if (item.getNama().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        patientList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        PatientRequest patient = patientList.get(position);
        holder.tvPasienId.setText(patient.getPasienId());
        
        String adminText = "Admin ID: " + (patient.getUserId() != null ? patient.getUserId() : "-");
        holder.tvUserId.setText(adminText);
        
        holder.tvNama.setText(patient.getNama());
        
        String jenKel = "l".equalsIgnoreCase(patient.getJenisKelamin()) ? "Laki-laki" : "Perempuan";
        holder.tvJenisKelamin.setText(jenKel);

        holder.tvTanggalLahir.setText(patient.getTanggalLahir());
        holder.tvEmail.setText(patient.getEmail());

        holder.tvEdit.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PatientFormActivity.class);
            intent.putExtra("IS_EDIT", true);
            intent.putExtra("PATIENT_DATA", patient);
            v.getContext().startActivity(intent);
        });

        holder.tvDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Hapus Data")
                    .setMessage("Apakah Anda yakin ingin menghapus data " + patient.getNama() + "?")
                    .setPositiveButton("Ya", (dialog, which) -> deletePatient(v, patient, position))
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private void deletePatient(View v, PatientRequest patient, int position) {
        ApiClient.getApiService().deletePasien(patient.getPasienId()).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                    patientList.remove(position);
                    patientListFull.remove(patient);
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
        return patientList.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvPasienId, tvUserId, tvNama, tvJenisKelamin, tvTanggalLahir, tvEmail, tvEdit, tvDelete;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPasienId = itemView.findViewById(R.id.tv_pasien_id);
            tvUserId = itemView.findViewById(R.id.tv_user_id);
            tvNama = itemView.findViewById(R.id.tv_nama);
            tvJenisKelamin = itemView.findViewById(R.id.tv_jenis_kelamin);
            tvTanggalLahir = itemView.findViewById(R.id.tv_tanggal_lahir);
            tvEmail = itemView.findViewById(R.id.tv_email);
            tvEdit = itemView.findViewById(R.id.tv_edit);
            tvDelete = itemView.findViewById(R.id.tv_delete);
        }
    }
}
