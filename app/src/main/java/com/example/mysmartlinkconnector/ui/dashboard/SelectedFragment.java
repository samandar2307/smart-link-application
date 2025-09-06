package com.example.mysmartlinkconnector.ui.dashboard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mysmartlinkconnector.DialogLinkAdapter;
import com.example.mysmartlinkconnector.Link;
import com.example.mysmartlinkconnector.LinkAdapter;
import com.example.mysmartlinkconnector.R;

import java.util.ArrayList;
import java.util.List;

public class SelectedFragment extends Fragment {

    private static final String TAG = "Details2Fragment";
    private RecyclerView recyclerView;
    private LinkAdapter linkAdapter;
    private DialogLinkAdapter dbHelper;
    private BroadcastReceiver favoriteUpdateReceiver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        try {
            View view = inflater.inflate(R.layout.fragment_details2, container, false);
            dbHelper = new DialogLinkAdapter(requireContext());

            recyclerView = view.findViewById(R.id.recyclerView);
            if (recyclerView == null) {
                Log.e(TAG, "RecyclerView not found in fragment_details2.xml");
                Toast.makeText(requireContext(), "Ошибка: список не найден", Toast.LENGTH_LONG).show();
                return view;
            }

            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            List<Link> links = getFavoriteLinks();
            Log.d(TAG, "Loaded " + links.size() + " favorite links");
            linkAdapter = new LinkAdapter(requireContext(), links);
            recyclerView.setAdapter(linkAdapter);

            favoriteUpdateReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    Log.d(TAG, "Received FAVORITE_UPDATED broadcast");
                    updateFavoriteLinks();
                }
            };
            IntentFilter filter = new IntentFilter("com.example.smartlinkconnector.FAVORITE_UPDATED");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                requireContext().registerReceiver(favoriteUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            }

            return view;
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage(), e);
            Toast.makeText(requireContext(), "Ошибка загрузки фрагмента: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return new View(requireContext());
        }
    }

    private List<Link> getFavoriteLinks() {
        List<Link> links = new ArrayList<>();
        Cursor cursor = dbHelper.getFavoriteLinks();
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_TITLE));
                    String url = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_URL));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_DESCRIPTION));
                    boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(DialogLinkAdapter.COL_FAVORITE)) == 1;
                    links.add(new Link(id, title, url, description, isFavorite));
                    Log.d(TAG, "Favorite link loaded: " + title);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parsing favorite links: " + e.getMessage(), e);
            } finally {
                cursor.close();
            }
        } else {
            Log.w(TAG, "No favorite links found in database");
        }
        return links;
    }

    private void updateFavoriteLinks() {
        List<Link> links = getFavoriteLinks();
        linkAdapter.updateLinks(links);
        Log.d(TAG, "Favorite links updated, count: " + linkAdapter.getItemCount());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (favoriteUpdateReceiver != null) {
            requireContext().unregisterReceiver(favoriteUpdateReceiver);
            favoriteUpdateReceiver = null;
        }
    }
}