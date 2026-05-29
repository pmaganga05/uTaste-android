package com.example.utaste.model;

public class Ingredient {

    private int id;
    private int recipeId;
    private String qrCode;
    private double quantity;

    // infos nutrition par 100g pour un ingredient
    private double carbohydrates100g;
    private double fat100g;
    private double proteins100g;
    private double fibers100g;
    private double salt100g;

    // nom simple pour ingredient
    private String name;



    // --- Constructeurs ---
    public Ingredient(int id, int recipeId, String qrCode, double quantity) {
        this.id = id;
        this.recipeId = recipeId;
        this.qrCode = qrCode;
        this.quantity = quantity;
    }

    public Ingredient(int recipeId, String qrCode, double quantity) {
        this.recipeId = recipeId;
        this.qrCode = qrCode;
        this.quantity = quantity;
    }


    public int getId() {
        return id;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public String getQrCode() {
        return qrCode;
    }

    public double getQuantity() {
        return quantity;
    }

    // retourne glucide pour 100g
    public double getCarbohydrates100g() {
        return carbohydrates100g;
    }

    // change glucide pour 100g
    public void setCarbohydrates100g(double carbohydrates100g) {
        this.carbohydrates100g = carbohydrates100g;
    }

    // retourne gras pour 100g
    public double getFat100g() {
        return fat100g;
    }

    // change gras pour 100g
    public void setFat100g(double fat100g) {
        this.fat100g = fat100g;
    }

    // retourne proteine pour 100g
    public double getProteins100g() {
        return proteins100g;
    }

    // change proteine pour 100g
    public void setProteins100g(double proteins100g) {
        this.proteins100g = proteins100g;
    }

    // retourne fibre pour 100g
    public double getFibers100g() {
        return fibers100g;
    }

    // change fibre pour 100g
    public void setFibers100g(double fibers100g) {
        this.fibers100g = fibers100g;
    }

    // retourne sel pour 100g
    public double getSalt100g() {
        return salt100g;
    }

    // change sel pour 100g
    public void setSalt100g(double salt100g) {
        this.salt100g = salt100g;
    }

    // retourne nom ingredient
    public String getName() {
        return name;
    }

    // change nom ingredient
    public void setName(String name) {
        this.name = name;
    }




    public void setId(int id) {
        this.id = id;
    }

    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "QR: " + qrCode + " (" + quantity + "%)";
    }
}
