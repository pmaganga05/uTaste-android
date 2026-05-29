package com.example.utaste.data;

import com.example.utaste.model.Ingredient;
import com.example.utaste.model.RecipeNutritionSummary;

import java.util.List;

// cette classe calcul le bilan nutrition pour une liste d ingredient
public class NutritionCalculator {

    // calcule le total en utilisant la quantite en pourcent
    public static RecipeNutritionSummary computeRecipeSummary(List<Ingredient> ingredients) {

        RecipeNutritionSummary sum = new RecipeNutritionSummary();

        for (Ingredient ing : ingredients) {
            double factor = ing.getQuantity() / 100.0;

            sum.totalCarbohydrates += factor * ing.getCarbohydrates100g();
            sum.totalFat += factor * ing.getFat100g();
            sum.totalProteins += factor * ing.getProteins100g();
            sum.totalFibers += factor * ing.getFibers100g();
            sum.totalSalt += factor * ing.getSalt100g();
        }

        return sum;
    }
}
