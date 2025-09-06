package com.example.mysmartlinkconnector;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LinkAdapter extends RecyclerView.Adapter<LinkAdapter.LinkViewHolder> {

    private static final String TAG = "LinkAdapter";
    private List<Link> links;
    private Context context;
    private DialogLinkAdapter dbHelper;

    public LinkAdapter(Context context, List<Link> links) {
        this.context = context;
        this.links = links;
        this.dbHelper = new DialogLinkAdapter(context);
        Log.d(TAG, "LinkAdapter initialized with " + links.size() + " links");
    }

    @NonNull
    @Override
    public LinkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_link, parent, false);
        Log.d(TAG, "ViewHolder created");
        return new LinkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LinkViewHolder holder, int position) {
        Link link = links.get(position);
        try {
            holder.linkTitle.setText(link.getTitle());
            holder.linkUrl.setText(link.getUrl());
            holder.linkDescription.setText(link.getDescription() != null ? link.getDescription() : "");
            holder.favoriteIcon.setImageResource(android.R.drawable.star_off);
            holder.favoriteIcon.setImageTintList(ContextCompat.getColorStateList(
                    context, link.isFavorite() ? R.color.yellow : android.R.color.black));

            holder.favoriteIcon.setOnClickListener(v -> {
                try {
                    boolean newFavoriteStatus = !link.isFavorite();
                    boolean success = dbHelper.updateFavoriteStatus((int) link.getId(), newFavoriteStatus);
                    if (success) {
                        link.setFavorite(newFavoriteStatus);
                        holder.favoriteIcon.setImageTintList(ContextCompat.getColorStateList(
                                context, newFavoriteStatus ? R.color.yellow : android.R.color.black));
                        Log.d(TAG, "Favorite updated for link id " + link.getId() + ": " + newFavoriteStatus);
                        // Отправляем broadcast для обновления
                        context.sendBroadcast(new Intent("com.example.smartlinkconnector.FAVORITE_UPDATED"));
                    } else {
                        Log.e(TAG, "Failed to update favorite for link id " + link.getId());
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Favorite click failed for link id " + link.getId() + ": " + e.getMessage());
                }
            });

            holder.itemView.setOnClickListener(v -> {
                try {
                    String url = link.getUrl();
                    if (url == null || url.trim().isEmpty()) {
                        Toast.makeText(context, "URL пустой", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Empty URL for link id " + link.getId());
                        return;
                    }

                    // Добавляем "https://" если схема отсутствует
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }

                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    context.startActivity(browserIntent);
                    Log.d(TAG, "Opening URL: " + url + " for link id " + link.getId());
                } catch (Exception e) {
                    Toast.makeText(context, "Failed to open URL", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to open URL for link id " + link.getId() + ": " + e.getMessage());
                }
            });

            Log.d(TAG, "Bound link: " + link.getTitle());
        } catch (Exception e) {
            Log.e(TAG, "Bind failed for position " + position + ": " + e.getMessage());
        }
    }

    @Override
    public int getItemCount() {
        return links.size();
    }

    public void updateLinks(List<Link> newLinks) {
        this.links = newLinks;
        notifyDataSetChanged();
        Log.d(TAG, "Links updated: " + newLinks.size());
    }

    static class LinkViewHolder extends RecyclerView.ViewHolder {
        TextView linkTitle;
        TextView linkUrl;
        TextView linkDescription;
        ImageView favoriteIcon;

        public LinkViewHolder(@NonNull View itemView) {
            super(itemView);
            linkTitle = itemView.findViewById(R.id.linkTitle);
            linkUrl = itemView.findViewById(R.id.linkUrl);
            linkDescription = itemView.findViewById(R.id.linkDescription);
            favoriteIcon = itemView.findViewById(R.id.favoriteIcon);
            Log.d(TAG, "ViewHolder initialized");
        }
    }
}