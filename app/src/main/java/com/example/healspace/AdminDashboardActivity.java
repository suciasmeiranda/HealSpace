package com.example.healspace;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Menampilkan identitas admin pada komponen header
        TextView tvWelcome = findViewById(R.id.tv_welcome_admin);
        String adminName = getIntent().getStringExtra("ADMIN_NAME");
        if (adminName != null) {
            tvWelcome.setText(adminName);
        }

        // Fungsi tombol logout untuk kembali ke halaman login
        ImageView ivLogout = findViewById(R.id.iv_logout);
        ivLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Shortcut untuk akses cepat ke form input data
        findViewById(R.id.btn_quick_pasien).setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientFormActivity.class);
            intent.putExtra("USER_ID", getIntent().getStringExtra("USER_ID"));
            startActivity(intent);
        });

        findViewById(R.id.btn_quick_booking).setOnClickListener(v -> {
            Intent intent = new Intent(this, KonsultasiFormActivity.class);
            startActivity(intent);
        });

        // Navigasi menuju halaman rekapitulasi data
        findViewById(R.id.card_pasien).setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientListActivity.class);
            intent.putExtra("USER_ID", getIntent().getStringExtra("USER_ID"));
            startActivity(intent);
        });
        
        findViewById(R.id.card_psikolog).setOnClickListener(v -> {
            Intent intent = new Intent(this, PsikologListActivity.class);
            startActivity(intent);
        });
            
        findViewById(R.id.card_booking).setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.card_catatan).setOnClickListener(v -> {
            Intent intent = new Intent(this, CatatanListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.card_invoice).setOnClickListener(v -> {
            Intent intent = new Intent(this, InvoiceListActivity.class);
            startActivity(intent);
        });

        // Navigasi ke referensi artikel eksternal via browser
        findViewById(R.id.btn_read_stress).setOnClickListener(v -> {
            String url = "https://www.who.int/news-room/questions-and-answers/item/stress";
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(android.net.Uri.parse(url));
            startActivity(i);
        });

        findViewById(R.id.btn_read_anxiety).setOnClickListener(v -> {
            String url = "https://www.who.int/news-room/fact-sheets/detail/anxiety-disorders";
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(android.net.Uri.parse(url));
            startActivity(i);
        });
    }
}
