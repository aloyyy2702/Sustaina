package com.example.sustaina;

public class EcoTip {
    private String title;
    private String description;
    private String category;
    private String url; // <--- NEW FIELD

    // Updated Constructor
    public EcoTip(String title, String description, String category, String url) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getUrl() { return url; } // <--- NEW GETTER
}
