package com.example.sustaina;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    DBHelper DB;
    TextView tvUsers, tvLogs;
    Button btnReset, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        DB = new DBHelper(this);

        tvUsers = findViewById(R.id.tvAdminUsers);
        tvLogs = findViewById(R.id.tvAdminLogs);
        btnReset = findViewById(R.id.btnResetApp);
        btnLogout = findViewById(R.id.btnLogoutAdmin);

        loadStats();

        // LOGOUT
        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(AdminActivity.this, LoginActivity.class));
            finish();
        });

        // RESET BUTTON
        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("⚠ SYSTEM WIPE")
                    .setMessage("This will delete ALL users, logs, and goals from this device. The Admin account will remain. Are you sure?")
                    .setPositiveButton("WIPE DATA", (dialog, which) -> {
                        DB.resetDatabase();
                        loadStats(); // Refresh numbers to 0
                        Toast.makeText(this, "System Reset Complete", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadStats() {
        int userCount = DB.getGlobalUserCount();
        int logCount = DB.getGlobalLogCount();

        tvUsers.setText(String.valueOf(userCount));
        tvLogs.setText(String.valueOf(logCount));
    }
}
