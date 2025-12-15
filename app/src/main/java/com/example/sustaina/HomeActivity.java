package com.example.sustaina;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    DBHelper DB;
    LinearLayout recentContainer;
    TextView tvHomeRank, tvHomePoints; // NEW VARIABLES

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        DB = new DBHelper(this);
        recentContainer = findViewById(R.id.recentActivitiesContainer);

        // Init New Views
        tvHomeRank = findViewById(R.id.tvHomeRank);
        tvHomePoints = findViewById(R.id.tvHomePoints);

        // Get Current User Email
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        String email = sp.getString("email", "");

        // Load Data
        loadHomeData(email);
        loadRecentActivities(email);

        // Navigation Logic
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            else if (id == R.id.nav_log) startActivity(new Intent(this, LogActivity.class));
            else if (id == R.id.nav_goals) startActivity(new Intent(this, GoalsActivity.class));
            else if (id == R.id.nav_tips) startActivity(new Intent(this, TipsActivity.class));
            else if (id == R.id.nav_profile) startActivity(new Intent(this, ProfileActivity.class));
            return true;
        });
    }

    private void loadHomeData(String email) {
        // 1. Get Points
        int points = DB.getTotalPoints(email);
        tvHomePoints.setText(points + " pts");

        // 2. Calculate Rank (Same logic as Profile)
        String rankName;
        if (points < 100) rankName = "🌱 Seedling";
        else if (points < 500) rankName = "🌿 Sapling";
        else if (points < 1000) rankName = "🌳 Young Tree";
        else rankName = "🌲 Guardian";

        tvHomeRank.setText(rankName);
    }

    private void loadRecentActivities(String email) {
        recentContainer.removeAllViews();
        Cursor cursor = DB.getUserActivities(email);

        if(cursor.getCount() == 0){
            // Optional: Show empty state
        } else {
            while(cursor.moveToNext()){
                View view = LayoutInflater.from(this).inflate(R.layout.item_recent_activity, recentContainer, false);
                TextView title = view.findViewById(R.id.tvActivityTitle);
                TextView date = view.findViewById(R.id.tvActivityDate);
                TextView points = view.findViewById(R.id.tvPoints);

                String typeData = cursor.getString(2);
                String notesData = cursor.getString(3);
                int pointsData = cursor.getInt(4);
                String dateData = cursor.getString(5);

                title.setText(typeData + (notesData.isEmpty() ? "" : " - " + notesData));
                date.setText(dateData);
                points.setText("+" + pointsData);

                recentContainer.addView(view);
            }
        }
    }
}