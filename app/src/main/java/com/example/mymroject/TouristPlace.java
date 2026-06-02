package com.example.mymroject;

public class TouristPlace {

    private int id;                    // ← أضفناه هنا (مهم جداً)
    private String name;
    private String type;
    private double latitude;
    private double longitude;
    private String description;

    // Store images as URI string
    private String smallIconUri;
    private String largeImageUri;

    // Governorate
    private String governorate;

    public TouristPlace() {
    }

    // Constructor with URIs (for gallery images)
    public TouristPlace(String name, String type, double latitude, double longitude,
                        String description, String smallIconUri, String largeImageUri, String governorate) {
        this.name = name;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.smallIconUri = smallIconUri;
        this.largeImageUri = largeImageUri;
        this.governorate = governorate;
    }

    // Constructor with int resources (for old static images)
    public TouristPlace(String name, String type, double latitude, double longitude,
                        String description, int iconRes, int imageRes, String governorate) {
        this.name = name;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.smallIconUri = String.valueOf(iconRes);
        this.largeImageUri = String.valueOf(imageRes);
        this.governorate = governorate;
    }

    // ====================== ID Getters & Setters ======================
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // ====================== Other Getters ======================
    public String getName() { return name; }
    public String getType() { return type; }
    public double getLat() { return latitude; }
    public double getLng() { return longitude; }
    public String getDescription() { return description; }
    public String getSmallIconUri() { return smallIconUri; }
    public String getLargeImageUri() { return largeImageUri; }
    public String getGovernorate() { return governorate; }

    // ====================== Setters ======================
    public void setName(String name) { this.name = name; }
    public void setType(String type) { this.type = type; }
    public void setDescription(String description) { this.description = description; }
    public void setSmallIconUri(String uri) { this.smallIconUri = uri; }
    public void setLargeImageUri(String uri) { this.largeImageUri = uri; }
    public void setGovernorate(String governorate) { this.governorate = governorate; }
}