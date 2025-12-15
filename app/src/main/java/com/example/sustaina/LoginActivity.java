package com.example.sustaina;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    DBHelper DB; // Call the database class

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        DB = new DBHelper(this); // Initialize DB

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString();
                String password = etPassword.getText().toString();

                if(email.equals("") || password.equals(""))
                    Toast.makeText(LoginActivity.this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                else {
                    // Check Database for Email and Password match
                    Boolean checkuserpass = DB.checkEmailPassword(email, password);

                    if(checkuserpass){
                        Toast.makeText(LoginActivity.this, "Sign In Successful", Toast.LENGTH_SHORT).show();

                        // ---------------------------------------------------------
                        // 1. SAVE THE SESSION (ADD THIS PART NOW)
                        // ---------------------------------------------------------
                        android.content.SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
                        android.content.SharedPreferences.Editor editor = sp.edit();
                        editor.putString("email", email); // We save the email variable you got from the text box above
                        editor.apply();
                        // ---------------------------------------------------------

                        // 2. NAVIGATE TO HOME PAGE
                        Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                        startActivity(intent);

                        // Optional: Finish this activity so they can't go back to login by pressing back
                        finish();

                    }else{
                        Toast.makeText(LoginActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}