package com.example.mymroject;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailEditText, passwordEditText;
    private MaterialButton loginButton, adminLoginButton;
    private TextView forgotPasswordText, signUpText;

    // 🟢 إضافة قاعدة البيانات
    private DatabaseHelper dbHelper;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.ed1);
        passwordEditText = findViewById(R.id.ed2);
        loginButton = findViewById(R.id.b2);
        adminLoginButton = findViewById(R.id.b3);
        forgotPasswordText = findViewById(R.id.fP);
        signUpText = findViewById(R.id.sg);



        // 🟢 تهيئة قاعدة البيانات
        dbHelper = new DatabaseHelper(this);
        dbHelper.getWritableDatabase();


        // User Login Button
        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                emailEditText.setError("Email is required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                passwordEditText.setError("Password is required");
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(LoginActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🟢 التحقق من المستخدم من جدول Users
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE email=? AND password=?",
                    new String[]{email, password});

            if (cursor.moveToFirst()) {
                Toast.makeText(LoginActivity.this, "Login successful ✓", Toast.LENGTH_SHORT).show();


                // الانتقال لواجهة MainActivity مرة واحدة فقط
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();

            } else {
                Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
            cursor.close();

        });

        // Admin Login Button
        adminLoginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (email.equals("admin@example.com") && password.equals("admin123")) {
                Toast.makeText(LoginActivity.this, "Admin Login Successful ✓", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Incorrect email or password!\nUse:\nadmin@example.com\nadmin123", Toast.LENGTH_LONG).show();
            }
        });

        // Forgot Password?
        forgotPasswordText.setOnClickListener(v -> {
            Toast.makeText(LoginActivity.this, "Under Development", Toast.LENGTH_SHORT).show();
        });

        // Sign up
        signUpText.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegistrationActivity.class));
        });
    }
}
