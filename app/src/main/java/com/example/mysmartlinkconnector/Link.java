package com.example.mysmartlinkconnector;

public class Link {
    private long id;
    private String title;
    private String url;
    private String description;
    private String category;
    private boolean favorite;

    public Link(long id, String title, String url, String description, boolean favorite) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.description = description;
        this.category = category;
        this.favorite = favorite;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}