package com.example.healspace;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.healspace.api.KonsultasiRequest;

public class CatatanDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catatan_detail);

        KonsultasiRequest item = (KonsultasiRequest) getIntent().getSerializableExtra("CATATAN_DATA");

        if (item != null) {
            ((TextView) findViewById(R.id.det_nama_pasien)).setText(item.getNamaPasien());
            ((TextView) findViewById(R.id.det_pasien_id)).setText("ID: " + item.getPasienId());
            ((TextView) findViewById(R.id.det_info_sesi)).setText("Sesi: " + item.getTanggalKonsul() + " • Dokter: " + item.getNamaPsikolog());
            ((TextView) findViewById(R.id.det_diagnosis)).setText(item.getDiagnosis());
            ((TextView) findViewById(R.id.det_rekomendasi)).setText(item.getRekomendasi());
        }

        findViewById(R.id.btn_back_detail).setOnClickListener(v -> finish());
    }
}
