package com.example.sustaina;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Vibrator; // Imported Vibrator
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogActivity extends AppCompatActivity {

    CardView cardWater, cardEnergy, cardRecycle, cardTransport, cardShopping, cardFood;
    EditText etNotes;
    Button btnLogActivity;
    TextView tvTodayCount;
    DBHelper DB;

    String selectedType = "";
    int selectedPoints = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        if(getSupportActionBar() != null) getSupportActionBar().hide();

        DB = new DBHelper(this);

        // Init Views
        cardWater = findViewById(R.id.cardWater);
        cardEnergy = findViewById(R.id.cardEnergy);
        cardRecycle = findViewById(R.id.cardRecycle);
        cardTransport = findViewById(R.id.cardTransport);
        cardShopping = findViewById(R.id.cardShopping);
        cardFood = findViewById(R.id.cardFood);
        etNotes = findViewById(R.id.etNotes);
        btnLogActivity = findViewById(R.id.btnLogActivity);
        tvTodayCount = findViewById(R.id.tvTodayCount);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        // Update the count for today immediately when page loads
        updateTodayCount();

        // --- Handle Card Selections ---
        cardWater.setOnClickListener(v -> selectCard("Save Water", 10, cardWater));
        cardEnergy.setOnClickListener(v -> selectCard("Save Energy", 15, cardEnergy));
        cardRecycle.setOnClickListener(v -> selectCard("Recycle", 20, cardRecycle));
        cardTransport.setOnClickListener(v -> selectCard("Transport", 25, cardTransport));
        cardShopping.setOnClickListener(v -> selectCard("Sustainable Shopping", 15, cardShopping));
        cardFood.setOnClickListener(v -> selectCard("Eco Food Choice", 12, cardFood));

        // --- Handle Log Button ---
        btnLogActivity.setOnClickListener(v -> {
            if (selectedType.isEmpty()) {
                Toast.makeText(this, "Please select an activity type", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            String email = sp.getString("email", "");

            String notes = etNotes.getText().toString();
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            // 1. Insert Activity
            Boolean checkInsert = DB.insertActivity(email, selectedType, notes, selectedPoints, date);

            if(checkInsert) {
                // 2. Update Goals & Check for Completion
                boolean goalCompleted = DB.updateGoalProgress(email, selectedType);

                // 3. SHOW GAMIFIED POPUP
                AlertDialog.Builder builder = new AlertDialog.Builder(LogActivity.this);

                if (goalCompleted) {
                    // --- VIBRATION TRIGGER ADDED HERE ---
                    triggerVibration();

                    builder.setTitle("🏆 QUEST COMPLETE!");
                    builder.setMessage("Outstanding! You completed the '" + selectedType + "' quest!\n\nReward: +100 Bonus Points!");
                } else {
                    builder.setTitle("✅ Quest Updated");
                    builder.setMessage("Great job! You logged '" + selectedType + "'.\n+" + selectedPoints + " points earned.\n\nCheck your Goals tab to see your progress!");
                }

                builder.setPositiveButton("Continue", (dialog, which) -> {
                    updateTodayCount();
                    selectedType = "";
                    etNotes.setText("");
                    resetCardColors();
                });

                builder.setCancelable(false);
                builder.show();

            } else {
                Toast.makeText(this, "Error Logging", Toast.LENGTH_SHORT).show();
            }
        });


        // Bottom Navigation Logic
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_log);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_log) {
                return true;
            } else if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(getApplicationContext(), GoalsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(getApplicationContext(), TipsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void updateTodayCount() {
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String email = sp.getString("email", "");

        int count = DB.getTodayCount(email);
        tvTodayCount.setText(count + " logged");
    }

    private void selectCard(String type, int points, CardView selectedCard) {
        selectedType = type;
        selectedPoints = points;
        resetCardColors();
        // Set selected to a light Green
        selectedCard.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
    }

    private void resetCardColors() {
        cardWater.setCardBackgroundColor(Color.WHITE);
        cardEnergy.setCardBackgroundColor(Color.WHITE);
        cardRecycle.setCardBackgroundColor(Color.WHITE);
        cardTransport.setCardBackgroundColor(Color.WHITE);
        cardShopping.setCardBackgroundColor(Color.WHITE);
        cardFood.setCardBackgroundColor(Color.WHITE);
    }

    // --- NEW HELPER METHOD FOR VIBRATION ---
    private void triggerVibration() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        // Vibrate for 500 milliseconds (half a second)
        if (v != null) {
            v.vibrate(500);
        }
    }
}