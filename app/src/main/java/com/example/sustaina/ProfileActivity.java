package com.example.sustaina;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    EditText etName, etEmail;
    TextView tvTotalPoints, tvTotalActivities;
    Button btnEdit, btnSignOut, btnDelete;
    DBHelper DB;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        DB = new DBHelper(this);

        // Get Current User
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userEmail = sp.getString("email", "");

        // Init Views
        etName = findViewById(R.id.etProfileName);
        etEmail = findViewById(R.id.etProfileEmail);
        tvTotalPoints = findViewById(R.id.tvTotalPoints);
        tvTotalActivities = findViewById(R.id.tvTotalActivities);
        btnEdit = findViewById(R.id.btnEditProfile);
        btnSignOut = findViewById(R.id.btnSignOut);
        btnDelete = findViewById(R.id.btnDeleteAccount);

        // Load Data (The Advanced Version with Streak)
        loadProfileData();

        // Sign Out Logic
        btnSignOut.setOnClickListener(v -> {
            // Clear Session
            SharedPreferences.Editor editor = sp.edit();
            editor.clear();
            editor.apply();

            // Go to Login
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Delete Account Logic
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());

        // Edit Profile Logic
        btnEdit.setOnClickListener(v ->
                Toast.makeText(this, "Edit feature coming soon!", Toast.LENGTH_SHORT).show()
        );

        // Bottom Nav Logic
        setupBottomNav();
    }

    private void loadProfileData() {
        // 1. Basic Info
        etEmail.setText(userEmail);
        String name = DB.getUserName(userEmail);
        etName.setText(name);

        int points = DB.getTotalPoints(userEmail);
        int count = DB.getTotalActivitiesCount(userEmail);

        // --- NEW: STREAK CALCULATION ---
        // This calls the function you added to DBHelper
        int streak = DB.getStreak(userEmail);

        tvTotalPoints.setText(String.valueOf(points));
        tvTotalActivities.setText(String.valueOf(count));

        // Find the Streak TextView (Ensure you added android:id="@+id/tvStreak" in XML)
        TextView tvStreak = findViewById(R.id.tvStreak);
        if (tvStreak != null) {
            tvStreak.setText(String.valueOf(streak));
        }

        // 2. RANK CALCULATION & PROGRESS
        TextView tvRank = findViewById(R.id.tvRank);
        TextView tvNextRank = findViewById(R.id.tvNextRank);
        ProgressBar progressNextRank = findViewById(R.id.progressNextRank);

        String rankName;
        int nextRankTarget;
        String nextRankName;

        if (points < 100) {
            rankName = "🌱 Seedling";
            nextRankTarget = 100;
            nextRankName = "Sapling";
        } else if (points < 500) {
            rankName = "🌿 Sapling";
            nextRankTarget = 500;
            nextRankName = "Young Tree";
        } else if (points < 1000) {
            rankName = "🌳 Young Tree";
            nextRankTarget = 1000;
            nextRankName = "Guardian";
        } else {
            rankName = "🌲 Guardian of Earth";
            nextRankTarget = 5000; // Max level
            nextRankName = "Max Level";
        }

        tvRank.setText(rankName);

        // Update Progress Bar
        if(nextRankName.equals("Max Level")) {
            tvNextRank.setText("You reached the top rank!");
            progressNextRank.setProgress(100);
        } else {
            tvNextRank.setText("Next: " + nextRankName + " (" + points + "/" + nextRankTarget + ")");
            // Calculate percentage safely
            if (nextRankTarget > 0) {
                int percentage = (points * 100) / nextRankTarget;
                progressNextRank.setProgress(percentage);
            }
        }

        // 3. UNLOCK BADGES logic
        ImageView badge1 = findViewById(R.id.imgBadge1);
        ImageView badge2 = findViewById(R.id.imgBadge2);
        ImageView badge3 = findViewById(R.id.imgBadge3);

        // Badge 1: First Step (Logged at least 1 activity)
        if (count > 0) {
            badge1.setColorFilter(Color.parseColor("#4CAF50")); // Green
        }

        // Badge 2: 100 Club (Points >= 100)
        if (points >= 100) {
            badge2.setColorFilter(Color.parseColor("#FFC107")); // Gold
        }

        // Badge 3: Pro Saver (Points >= 500)
        if (points >= 500) {
            badge3.setColorFilter(Color.parseColor("#2196F3")); // Blue
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure? This will delete all your points, logs, and goals permanently.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Perform Delete
                    DB.deleteAccount(userEmail);

                    // Clear Session & Go to Login
                    SharedPreferences.Editor editor = getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit();
                    editor.clear();
                    editor.apply();

                    Toast.makeText(this, "Account Deleted", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0,0);
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(getApplicationContext(), LogActivity.class));
                overridePendingTransition(0,0);
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(getApplicationContext(), GoalsActivity.class));
                overridePendingTransition(0,0);
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(getApplicationContext(), TipsActivity.class));
                overridePendingTransition(0,0);
            }
            return true;
        });
    }
}