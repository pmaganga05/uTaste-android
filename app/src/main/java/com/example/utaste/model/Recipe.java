package com.example.utaste.model;

public class Recipe {

    private int id;
    private String name;
    private String description;
    private String imageUri; // URI stockée en texte
    public Recipe() {}


    public Recipe(int id, String name, String description, String imageUri) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUri = imageUri;
    }

    public Recipe(String name, String description, String imageUri) {
        this(-1, name, description, imageUri);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUri() { return imageUri; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
