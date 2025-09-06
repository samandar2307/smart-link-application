package com.example.mysmartlinkconnector;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private ProfileDatabaseHelper dbHelper;
    private EditText editTextName, editTextSurname;
    private Button buttonSaveChanges;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new ProfileDatabaseHelper(this);

        editTextName = findViewById(R.id.editTextName);
        editTextSurname = findViewById(R.id.editTextSurname);
        buttonSaveChanges = findViewById(R.id.buttonSaveChanges);

        // Получаем email из SharedPreferences
        String savedEmail = getSharedPreferences("profile", Context.MODE_PRIVATE)
                .getString("profile_email", "");

        // Получаем имя из базы данных
        String fullName = dbHelper.getProfileName(savedEmail);
        if (fullName != null) {
            String[] nameParts = fullName.split(" ");
            if (nameParts.length >= 2) {
                editTextName.setText(nameParts[0]);
                editTextSurname.setText(nameParts[1]);
            }
        }

        // Сохранение изменений
        buttonSaveChanges.setOnClickListener(v -> {
            String newName = editTextName.getText().toString().trim();
            String newSurname = editTextSurname.getText().toString().trim();

            if (newName.isEmpty() || newSurname.isEmpty()) {
                Toast.makeText(this, "Please fill in all gaps", Toast.LENGTH_SHORT).show();
            } else {
                String newFullName = newName + " " + newSurname;
                boolean success = dbHelper.updateProfile(savedEmail, newFullName);

                if (success) {
                    getSharedPreferences("profile", Context.MODE_PRIVATE)
                            .edit()
                            .putString("profile_name", newName)
                            .putString("profile_surname", newSurname)
                            .apply();
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Profile update error", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
