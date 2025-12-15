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

    // Flag to track if we are currently editing
    boolean isEditing = false;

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

        loadProfileData();

        // --- NEW: EDIT PROFILE LOGIC ---
        btnEdit.setOnClickListener(v -> {
            if (!isEditing) {
                // START EDITING MODE
                isEditing = true;
                etName.setEnabled(true);   // Unlock the Name field
                etName.requestFocus();     // Put cursor in the box
                etName.setSelection(etName.getText().length()); // Move cursor to end
                btnEdit.setText("Save Changes");
                btnEdit.setBackgroundColor(Color.parseColor("#4CAF50")); // Turn button Green
            } else {
                // SAVE CHANGES MODE
                String newName = etName.getText().toString();

                if (newName.isEmpty()) {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success = DB.updateProfile(userEmail, newName);
                    if (success) {
                        Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                        // Lock everything back up
                        isEditing = false;
                        etName.setEnabled(false);
                        btnEdit.setText("Edit Profile");
                        btnEdit.setBackgroundResource(R.drawable.rounded_button); // Reset color
                    } else {
                        Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Sign Out Logic
        btnSignOut.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sp.edit();
            editor.clear();
            editor.apply();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Delete Account Logic
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());

        setupBottomNav();
    }

    private void loadProfileData() {
        // 1. Basic Info
        etEmail.setText(userEmail); // Email stays locked (it's the ID)

        // Ensure name is loaded and locked initially
        String name = DB.getUserName(userEmail);
        etName.setText(name);
        etName.setEnabled(false); // Make sure it starts locked

        int points = DB.getTotalPoints(userEmail);
        int count = DB.getTotalActivitiesCount(userEmail);
        int streak = DB.getStreak(userEmail);

        tvTotalPoints.setText(String.valueOf(points));
        tvTotalActivities.setText(String.valueOf(count));

        TextView tvStreak = findViewById(R.id.tvStreak);
        if (tvStreak != null) {
            tvStreak.setText(String.valueOf(streak));
        }

        // 2. RANK CALCULATION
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
            nextRankTarget = 5000;
            nextRankName = "Max Level";
        }

        tvRank.setText(rankName);

        if(nextRankName.equals("Max Level")) {
            tvNextRank.setText("Top Rank Reached!");
            progressNextRank.setProgress(100);
        } else {
            tvNextRank.setText("Next: " + nextRankName + " (" + points + "/" + nextRankTarget + ")");
            if (nextRankTarget > 0) {
                int percentage = (points * 100) / nextRankTarget;
                progressNextRank.setProgress(percentage);
            }
        }

        // 3. BADGES
        ImageView badge1 = findViewById(R.id.imgBadge1);
        ImageView badge2 = findViewById(R.id.imgBadge2);
        ImageView badge3 = findViewById(R.id.imgBadge3);

        if (count > 0) badge1.setColorFilter(Color.parseColor("#4CAF50"));
        if (points >= 100) badge2.setColorFilter(Color.parseColor("#FFC107"));
        if (points >= 500) badge3.setColorFilter(Color.parseColor("#2196F3"));
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure? This will delete all data.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    DB.deleteAccount(userEmail);
                    SharedPreferences.Editor editor = getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit();
                    editor.clear();
                    editor.apply();
                    startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) startActivity(new Intent(this, HomeActivity.class));
            else if (id == R.id.nav_log) startActivity(new Intent(this, LogActivity.class));
            else if (id == R.id.nav_goals) startActivity(new Intent(this, GoalsActivity.class));
            else if (id == R.id.nav_tips) startActivity(new Intent(this, TipsActivity.class));
            return true;
        });
    }
}