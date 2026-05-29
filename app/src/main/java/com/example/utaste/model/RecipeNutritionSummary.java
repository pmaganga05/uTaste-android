package com.example.utaste.model;

// petit objet pour stocker le bilan nutrition d une recette
public class RecipeNutritionSummary {

    public double totalCarbohydrates;
    public double totalFat;
    public double totalProteins;
    public double totalFibers;
    public double totalSalt;

    public double getTotalCalories(){
        double carbCalories = totalCarbohydrates * 4 ;
        double fatCalories = totalFat * 9 ;
        double proteinCalories = totalProteins * 4 ;

        return carbCalories + fatCalories + proteinCalories;
    }
}
