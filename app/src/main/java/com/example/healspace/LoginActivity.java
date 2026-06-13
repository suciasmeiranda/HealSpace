package com.example.healspace;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.healspace.api.ApiClient;
import com.example.healspace.api.LoginRequest;
import com.example.healspace.api.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login_submit);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Harap isi semua bidang", Toast.LENGTH_SHORT).show();
                } else {
                    performLogin(username, password);
                }
            });
        }
    }

    private void performLogin(String username, String password) {
        LoginRequest loginRequest = new LoginRequest(username, password);
        Call<LoginResponse> call = ApiClient.getApiService().login(loginRequest);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.isSuccess()) {
                        String role = loginResponse.getRole();
                        String displayName = loginResponse.getUsername() != null ? loginResponse.getUsername() : username;
                        
                        Toast.makeText(LoginActivity.this, "Login Berhasil sebagai " + role, Toast.LENGTH_SHORT).show();
                        
                        Intent intent;
                        if ("admin".equalsIgnoreCase(role)) {
                            intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                            intent.putExtra("ADMIN_NAME", displayName);
                        } else if ("psikolog".equalsIgnoreCase(role)) {
                            intent = new Intent(LoginActivity.this, PsikologDashboardActivity.class);
                            intent.putExtra("USER_NAME", displayName);
                        } else {
                            Toast.makeText(LoginActivity.this, "Role tidak dikenali!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        intent.putExtra("USER_ID", loginResponse.getUserId());
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Login Gagal: " + loginResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    try {
                        String errorMsg = response.errorBody() != null ? response.errorBody().string() : "Unknown Error";
                        Log.e("LoginActivity", "Server Error: " + errorMsg);
                        Toast.makeText(LoginActivity.this, "Server Error: Cek Logcat untuk detail", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("LoginActivity", "Error: " + t.getMessage());
                Toast.makeText(LoginActivity.this, "Koneksi Gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}