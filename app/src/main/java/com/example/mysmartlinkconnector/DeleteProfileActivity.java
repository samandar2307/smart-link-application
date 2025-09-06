package com.example.mysmartlinkconnector;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DeleteProfileActivity extends AppCompatActivity {

    private ProfileDatabaseHelper dbHelper;
    private Button buttonConfirmDelete, buttonCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_profile);

        dbHelper = new ProfileDatabaseHelper(this);
        buttonConfirmDelete = findViewById(R.id.buttonConfirmDelete);
        buttonCancel = findViewById(R.id.buttonCancel);

        String savedEmail = getSharedPreferences("profile", Context.MODE_PRIVATE)
                .getString("profile_email", "");

        buttonConfirmDelete.setOnClickListener(v -> {
            if (dbHelper.deleteProfile(savedEmail)) {
                // Очистка SharedPreferences
                getSharedPreferences("profile", Context.MODE_PRIVATE).edit().clear().apply();

                Toast.makeText(this, "Profile deleted", Toast.LENGTH_SHORT).show();

                // Вернуться на главный экран
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error while deleting", Toast.LENGTH_SHORT).show();
            }
        });

        buttonCancel.setOnClickListener(v -> finish());

    }

}
