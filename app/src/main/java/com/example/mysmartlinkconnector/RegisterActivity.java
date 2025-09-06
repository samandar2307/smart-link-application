package com.example.mysmartlinkconnector;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private ProfileDatabaseHelper dbHelper;
    private EditText editTextName, editTextSurname, editTextEmail;
    private Button buttonRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new ProfileDatabaseHelper(this);

        editTextName = findViewById(R.id.editTextName);
        editTextSurname = findViewById(R.id.editTextSurname);
        editTextEmail = findViewById(R.id.editTextEmail);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonRegister.setOnClickListener(v -> {
            String name = editTextName.getText().toString();
            String surname = editTextSurname.getText().toString();
            String email = editTextEmail.getText().toString();

            if (name.isEmpty() || surname.isEmpty() || email.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Please fill in all gaps", Toast.LENGTH_SHORT).show();
            } else {
                String fullName = name + " " + surname;
                Log.d("RegisterDebug", "Registering user: " + fullName + ", Email: " + email);

                boolean success = dbHelper.insertProfile(email, fullName);

                if (success) {
                    getSharedPreferences("profile", Context.MODE_PRIVATE)
                            .edit()
                            .putString("profile_email", email)
                            .putString("profile_name", fullName)
                            .apply();
                    Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registration error: insertProfile returned false", Toast.LENGTH_SHORT).show();

                }
            }
        });
    }
}
