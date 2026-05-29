package com.example.utaste.model;

public class RecipePlusCalories {
    private long id ;
    private String name ;
    private String description ;
    private String imageUri ;
    private double totalCalories ;
    public RecipePlusCalories(int id, String name, String description, String imageUri, double totalCalories) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUri = imageUri;
        this.totalCalories = totalCalories ;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {

        return description;
    }

    public String getImageUri() {

        return imageUri;
    }

    public double getTotalCalories() {

        return totalCalories;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
