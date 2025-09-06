package com.example.mysmartlinkconnector.ui.home;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.mysmartlinkconnector.CategoryActivity;
import com.example.mysmartlinkconnector.DeleteProfileActivity;
import com.example.mysmartlinkconnector.EditProfileActivity;
import com.example.mysmartlinkconnector.R;
import com.example.mysmartlinkconnector.RegisterActivity;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";

    private TextView profileName;
    private ImageView profileMenu;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        profileName = view.findViewById(R.id.profileName);
        profileMenu = view.findViewById(R.id.profileMenu);

        // Получение имени из SharedPreferences
        SharedPreferences prefs = requireContext().getSharedPreferences("profile", Context.MODE_PRIVATE);
        String name = prefs.getString("profile_name", "");

        if (!name.isEmpty()) {
            profileName.setText(name);
        } else {
            profileName.setText("Name and Surname");
        }
        CardView cardStudy = view.findViewById(R.id.cardStudy);
        CardView cardSport = view.findViewById(R.id.cardSport);
        CardView cardNews = view.findViewById(R.id.cardNews);
        CardView cardOther = view.findViewById(R.id.cardOther);
        cardStudy.setOnClickListener(v -> openCategoryActivity("Education"));
        cardSport.setOnClickListener(v -> openCategoryActivity("Sport"));
        cardNews.setOnClickListener(v -> openCategoryActivity("News"));
        cardOther.setOnClickListener(v -> openCategoryActivity("Others"));
        // Меню по нажатию на иконку настроек
        profileMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), profileMenu);
            popup.getMenuInflater().inflate(R.menu.menu_profile, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_edit) {
                    // Переход к EditProfileActivity
                    Intent intent = new Intent(requireContext(), EditProfileActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.action_delete) {
                    // Переход к DeleteProfileActivity
                    Intent intent = new Intent(requireContext(), DeleteProfileActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id==R.id.action_register) {
                    Intent intent = new Intent(requireContext(), RegisterActivity.class);
                    startActivity(intent);
                    return true;
                }
                return false;
            });

            popup.show();
        });

        return view;
    }
    private void openCategoryActivity(String category) {
        Log.d(TAG, "4. Card clicked: " + category);
        if (getActivity() == null) {
            Log.e(TAG, "Activity is null for category: " + category);
            return;
        }
        try {
            Intent intent = new Intent(getActivity(), CategoryActivity.class);
            intent.putExtra("category", category);
            startActivity(intent);
            Log.d(TAG, "5. CategoryActivity started for: " + category);
        } catch (Exception e) {
            Log.e(TAG, "Failed to start CategoryActivity for " + category + ": " + e.getMessage(), e);
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences prefs = requireContext().getSharedPreferences("profile", Context.MODE_PRIVATE);
        String name = prefs.getString("profile_name", "");
        String surname = prefs.getString("profile_surname", "");

        if (!name.isEmpty()) {
            profileName.setText(name+" "+surname);
        } else {
            profileName.setText("Name and Surname");
        }
    }

}
