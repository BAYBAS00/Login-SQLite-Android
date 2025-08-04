package com.example.loginsqlite;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText txtUsername, txtPassword;
    private Button btnLogin;
    private TextView txtRegister;
    private DatabaseHelper databaseHelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- Cek Session di sini sebelum mengatur layout ---
        // Inisialisasi SharedPreferences
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);

        // Periksa apakah username sudah tersimpan (pengguna sudah login sebelumnya)
        String storedUsername = sharedPreferences.getString("username", null);
        if (storedUsername != null) {
            // Jika ada username, langsung navigasi ke MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Tutup LoginActivity
            return; // Hentikan eksekusi onCreate
        }
        // --- Akhir dari Cek Session ---

        setContentView(R.layout.activity_login);

        // Inisialisasi DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Hubungkan variabel dengan elemen UI
        txtUsername = findViewById(R.id.txtUsername);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);

        // Listener untuk tombol Login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ambil nilai dari input
                String username = txtUsername.getText().toString().trim();
                String password = txtPassword.getText().toString().trim();

                // Cek apakah ada input yang kosong
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Username dan password harus diisi!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Cek kredensial pengguna di database
                if (databaseHelper.checkUser(username, password)) {
                    // Jika cocok, simpan username ke SharedPreferences
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("username", username);
                    editor.apply();

                    Toast.makeText(LoginActivity.this, "Login Berhasil!", Toast.LENGTH_SHORT).show();
                    // Navigasi ke MainActivity
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish(); // Tutup LoginActivity agar tidak bisa kembali dengan tombol back
                } else {
                    Toast.makeText(LoginActivity.this, "Username atau password salah.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Listener untuk teks Register
        txtRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigasi ke RegisterActivity
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}
