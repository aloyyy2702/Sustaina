package com.example.sustaina;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TipsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TipsAdapter adapter;
    List<EcoTip> tipsList;
    ProgressBar progressBar;

    // YOUR REAL API KEY
    private static final String API_KEY = "9aadf5e2aed44b4db211abf1015a5c6f";

    // --- UPDATED SEARCH QUERY ---
    // We now search for "eco tips" OR "green living" to filter out boring political news
    // %22 means quotes ("") which forces an exact phrase match
    private static final String API_URL = "https://newsapi.org/v2/everything?q=%22eco%20tips%22%20OR%20%22green%20living%22%20OR%20%22environment%20hacks%22&language=en&sortBy=relevancy&pageSize=20&apiKey=" + API_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        recyclerView = findViewById(R.id.recyclerViewTips);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tipsList = new ArrayList<>();
        adapter = new TipsAdapter(tipsList);
        recyclerView.setAdapter(adapter);

        // Fetch Data from Real API
        fetchTipsFromApi();

        // Bottom Nav Logic
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_tips);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                overridePendingTransition(0, 0);
            } else if (id == R.id.nav_log) {
                startActivity(new Intent(getApplicationContext(), LogActivity.class));
                overridePendingTransition(0, 0);
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(getApplicationContext(), GoalsActivity.class));
                overridePendingTransition(0, 0);
            } else if (id == R.id.nav_profile) {
                // THIS IS THE PART YOU WERE LIKELY MISSING
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return true;
        });
    }

    private void fetchTipsFromApi() {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                API_URL,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        // 1. Get the "articles" array
                        JSONArray articlesArray = response.getJSONArray("articles");

                        for (int i = 0; i < articlesArray.length(); i++) {
                            JSONObject articleObj = articlesArray.getJSONObject(i);

                            String title = articleObj.getString("title");
                            String desc = articleObj.getString("description");
                            String url = articleObj.getString("url"); // <--- GRAB THE URL
                            String source = articleObj.getJSONObject("source").getString("name");

                            if (title.equals("[Removed]") || desc.equals("null") || desc.isEmpty()) continue;

                            // Pass the URL to the new EcoTip
                            tipsList.add(new EcoTip(title, desc, source, url));
                        }
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(TipsActivity.this, "Error parsing news", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    // Print specific error to help debug
                    String errorMsg = error.toString();
                    if (error.networkResponse != null) {
                        errorMsg = "Status Code: " + error.networkResponse.statusCode;
                    }
                    Toast.makeText(TipsActivity.this, "Network Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                }
        ) {
            // Trick NewsAPI into thinking we are a browser
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("User-Agent", "Mozilla/5.0");
                return headers;
            }
        };

        queue.add(jsonObjectRequest);
    }
}