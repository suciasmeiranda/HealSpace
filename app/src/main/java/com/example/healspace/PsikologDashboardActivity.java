package com.example.healspace;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PsikologDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psikolog_dashboard);

        // 1. Setup Welcome
        TextView tvWelcome = findViewById(R.id.tv_welcome_psikolog);
        String name = getIntent().getStringExtra("USER_NAME");
        if (name != null) {
            tvWelcome.setText("Halo, " + name);
        }

        // 2. Setup Logout
        ImageView ivLogout = findViewById(R.id.iv_logout_psikolog);
        ivLogout.setOnClickListener(v -> {
            Intent intent = new Intent(PsikologDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // 3. Grid Menu Click
        findViewById(R.id.card_pasien_psikolog).setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientListActivity.class);
            intent.putExtra("USER_ID", getIntent().getStringExtra("USER_ID"));
            startActivity(intent);
        });

        findViewById(R.id.card_catatan_psikolog).setOnClickListener(v -> {
            Intent intent = new Intent(this, CatatanListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.card_jadwal_psikolog).setOnClickListener(v -> 
            Toast.makeText(this, "Fitur Jadwal akan segera hadir", Toast.LENGTH_SHORT).show());
    }
}
