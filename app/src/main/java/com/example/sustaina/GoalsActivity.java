package com.example.sustaina;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class GoalsActivity extends AppCompatActivity {

    LinearLayout goalsContainer;
    Button btnAddGoal;
    DBHelper DB;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        DB = new DBHelper(this);
        goalsContainer = findViewById(R.id.goalsContainer);
        btnAddGoal = findViewById(R.id.btnAddGoal);

        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        userEmail = sp.getString("email", "");

        loadGoals();

        // Add Goal Button Logic (Shows a simple popup dialog)
        btnAddGoal.setOnClickListener(v -> showAddGoalDialog());

        // Inside HomeActivity.java

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_goals);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_goals) {
                return true; // Already here
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(getApplicationContext(), LogActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_tips) {
                // THIS IS THE PART YOU WERE LIKELY MISSING
                startActivity(new Intent(getApplicationContext(), TipsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                // THIS IS THE PART YOU WERE LIKELY MISSING
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void loadGoals() {
        goalsContainer.removeAllViews();
        Cursor cursor = DB.getGoals(userEmail);

        if (cursor.getCount() == 0) {
            // Optional: Show "No goals yet" text
        } else {
            while (cursor.moveToNext()) {
                // Get data
                int id = cursor.getInt(0);
                String title = cursor.getString(2);
                int progress = cursor.getInt(3);
                int target = cursor.getInt(4);
                String unit = cursor.getString(5);

                // Inflate Row
                View view = LayoutInflater.from(this).inflate(R.layout.item_goal, goalsContainer, false);

                TextView tvTitle = view.findViewById(R.id.tvGoalTitle);
                TextView tvProgress = view.findViewById(R.id.tvGoalProgress);
                TextView tvPercentage = view.findViewById(R.id.tvPercentage);
                ProgressBar progressBar = view.findViewById(R.id.progressBarGoal);
                View btnDelete = view.findViewById(R.id.btnDeleteGoal);

                tvTitle.setText(title);
                tvProgress.setText(progress + " / " + target + " " + unit);

                // Calculate Percentage
                int percent = (progress * 100) / target;
                if(percent > 100) percent = 100; // Cap at 100

                progressBar.setProgress(percent);
                tvPercentage.setText(percent + "% complete");

                // Change color if complete
                if(percent == 100) {
                    tvPercentage.setText("Completed! 🎉");
                    tvPercentage.setTextColor(getResources().getColor(R.color.sustaina_green));
                }

                // Delete Logic
                btnDelete.setOnClickListener(v -> {
                    DB.deleteGoal(id);
                    loadGoals(); // Refresh list
                    Toast.makeText(this, "Goal removed", Toast.LENGTH_SHORT).show();
                });

                goalsContainer.addView(view);
            }
        }
    }
    private void showAddGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Start a New Quest");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 20);

        // 1. REPLACEMENT: Use Spinner (Dropdown) instead of EditText
        final android.widget.Spinner typeSpinner = new android.widget.Spinner(this);

        // These MUST match the names in your LogActivity buttons exactly!
        String[] activityTypes = {"Save Water", "Save Energy", "Recycle", "Transport", "Sustainable Shopping", "Eco Food Choice"};

        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, activityTypes);
        typeSpinner.setAdapter(adapter);
        layout.addView(typeSpinner);

        // 2. Target Input (Same as before)
        final EditText targetInput = new EditText(this);
        targetInput.setHint("Target Number (e.g., 50)");
        targetInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(targetInput);

        // 3. Unit Input (Same as before)
        final EditText unitInput = new EditText(this);
        unitInput.setHint("Unit (e.g., liters, items)");
        layout.addView(unitInput);

        builder.setView(layout);

        builder.setPositiveButton("Start Quest", (dialog, which) -> {
            // Get selected item from dropdown
            String title = typeSpinner.getSelectedItem().toString();
            String targetStr = targetInput.getText().toString();
            String unit = unitInput.getText().toString();

            if(!targetStr.isEmpty()) {
                DB.addGoal(userEmail, title, Integer.parseInt(targetStr), unit);
                loadGoals();
                Toast.makeText(this, "Quest Started: " + title, Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}

