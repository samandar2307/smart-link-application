package com.example.mysmartlinkconnector;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    private static final String TAG = "CategoryActivity";
    private boolean isFavorite = false;
    private LinkAdapter linkAdapter;
    private DialogLinkAdapter dbHelper;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_category);
            Log.d(TAG, "6. CategoryActivity created");
        } catch (Exception e) {
            Log.e(TAG, "Failed to load activity_category: " + e.getMessage(), e);
            finish();
            return;
        }

        category = getIntent().getStringExtra("category");
        if (category == null) {
            category = "Unknown";
        }
        Log.d(TAG, "7. Category received: " + category);

        try {
            TextView categoryText = findViewById(R.id.categoryText);
            EditText editUrl = findViewById(R.id.editUrl);
            EditText editTitle = findViewById(R.id.editTitle);
            EditText editDescription = findViewById(R.id.editDescription);
            ImageButton starButton = findViewById(R.id.starButton);
            Button addButton = findViewById(R.id.addButton);
            Button closeButton = findViewById(R.id.closeButton);
            RecyclerView recyclerView = findViewById(R.id.recyclerView);

//            if (categoryText == null || editUrl == null || editTitle == null || editDescription == null ||
//                    starButton == null || addButton == null || closeButton == null || recyclerView == null) {
//                Log.e(TAG, "8. One or more views not found");
//                finish();
//                return;
//            }

            Log.d(TAG, "8. All views found");
            categoryText.setText("Category: " + category);

            // Настройка RecyclerView
            dbHelper = new DialogLinkAdapter(this);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            List<Link> links = getLinksByCategory(category);
            linkAdapter = new LinkAdapter(this, links);
            recyclerView.setAdapter(linkAdapter);
//            Log.d(TAG, "RecyclerView initialized with " + links.size() + " links");

            // Star button: toggle favorite status
            starButton.setOnClickListener(v -> {
                isFavorite = !isFavorite;
                starButton.setImageResource(isFavorite ? android.R.drawable.star_on : android.R.drawable.star_off);
                starButton.setImageTintList(ContextCompat.getColorStateList(
                        this, isFavorite ? R.color.yellow : android.R.color.black));
                Log.d(TAG, "9. Star button clicked, isFavorite: " + isFavorite);
            });

            // Add button: save link to database and update RecyclerView
            addButton.setOnClickListener(v -> {
                String url = editUrl.getText().toString().trim();
                String title = editTitle.getText().toString().trim();
                String description = editDescription.getText().toString().trim();

                if (url.isEmpty() || title.isEmpty()) {
                    Toast.makeText(this, "URL and title are required", Toast.LENGTH_SHORT).show();
                    Log.w(TAG, "10. Add button clicked, validation failed");
                    return;
                }

                boolean success = dbHelper.addLink(title, url, description, category, isFavorite);
                if (success) {
                    Toast.makeText(this, "Link added", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "10. Add button clicked, link added: " + title);
                    // Обновляем RecyclerView
                    List<Link> updatedLinks = getLinksByCategory(category);
                    linkAdapter.updateLinks(updatedLinks);
                    // Очищаем поля
                    editUrl.setText("");
                    editTitle.setText("");
                    editDescription.setText("");
                    isFavorite = false;
                    starButton.setImageResource(android.R.drawable.star_off);
                    starButton.setImageTintList(ContextCompat.getColorStateList(this, android.R.color.black));
                    // Отправляем broadcast для обновления Details2Fragment
                    Intent broadcast = new Intent("com.example.smartlinkconnector.FAVORITE_UPDATED");
                    sendBroadcast(broadcast);
                } else {
                    Toast.makeText(this, "Error adding link", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "10. Add button clicked, failed to add link: " + title);
                }
            });

            // Close button: finish activity
            closeButton.setOnClickListener(v -> {
                Log.d(TAG, "11. Close button clicked");
                finish();
            });
        } catch (Exception e) {
            Log.e(TAG, "Failed to set up views: " + e.getMessage(), e);
            finish();
        }
    }

    private List<Link> getLinksByCategory(String category) {
        List<Link> links = new ArrayList<>();
        Cursor cursor = dbHelper.getLinksByCategory(category);
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_TITLE));
                    String url = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_URL));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_DESCRIPTION));
                    boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_FAVORITE)) == 1;
                    links.add(new Link(id, title, url, description, isFavorite));
                    Log.d(TAG, "Link loaded: " + title);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parsing links: " + e.getMessage(), e);
            } finally {
                cursor.close();
            }
        } else {
            Log.w(TAG, "No links found for category: " + category);
        }
        return links;
    }
}