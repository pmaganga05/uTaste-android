package com.example.utaste;

import static org.junit.Assert.assertEquals;

import com.example.utaste.data.NutritionCalculator ;
import com.example.utaste.data.OpenFoodFactsManager ;

import com.example.utaste.model.Ingredient;
import com.example.utaste.model.RecipeNutritionSummary;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class IngredientManagementUnitTest {

    @Test
    public void applyNutrInfoToIngOverwriteTest(){
        OpenFoodFactsManager.NutritionInfo info = new OpenFoodFactsManager.NutritionInfo() ;
        Ingredient a = new Ingredient(1,4,"QRCODE-A", 33) ;
        info.name = "Poulet" ;
        info.carbohydrates100g = 0 ;
        info.fat100g = 5 ;
        info.proteins100g = 65 ;
        info.fibers100g = 0 ;
        info.salt100g = 3 ;

        OpenFoodFactsManager.NutritionInfo info2 = new OpenFoodFactsManager.NutritionInfo() ;
        info2.name = "Cordon bleu" ;
        info2.carbohydrates100g = 20 ;
        info2.fat100g = 15 ;
        info2.proteins100g = 30 ;
        info2.fibers100g = 0 ;
        info2.salt100g = 1 ;

        OpenFoodFactsManager ofm = new OpenFoodFactsManager() ;
        ofm.applyNutritionToIngredient(a,info);
        ofm.applyNutritionToIngredient(a,info2);
        assertEquals("Cordon bleu", a.getName());
        assertEquals(20, a.getCarbohydrates100g(), 0.001);
        assertEquals(15, a.getFat100g(), 0.001) ;
        assertEquals(30, a.getProteins100g(), 0.001);
        assertEquals(0, a.getFibers100g(), 0.001);
        assertEquals(1, a.getSalt100g(), 0.001);


    }
    private static double kcalCalculator(RecipeNutritionSummary s){
        return s.totalCarbohydrates * 4.0 + s.totalProteins      * 4.0  + s.totalFat           * 9.0;
    }

    @Test
    public void computeRecipeSummary_oneIngredient_50percent() {
        Ingredient a = new Ingredient(1, 10, "QRCODE-A", 50.0);
        a.setCarbohydrates100g(40.0);
        a.setProteins100g(10.0);
        a.setFat100g(8.0);
        a.setFibers100g(6.0);
        a.setSalt100g(1.2);

        List<Ingredient> xs = Collections.singletonList(a);
        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(xs);

        assertEquals(20.0, s.totalCarbohydrates, 0.001);
        assertEquals(5.0,  s.totalProteins,      0.001);
        assertEquals(4.0,  s.totalFat,           0.001);
        assertEquals(3.0,  s.totalFibers,        0.001);
        assertEquals(0.6,  s.totalSalt,          0.001);
    }
    @Test
    public void computeRecipeSummaryCalories() {
        Ingredient a = new Ingredient(2, 10, "QRCODE-A", 40.0);
        a.setCarbohydrates100g(60.0);
        a.setProteins100g(20.0);
        a.setFat100g(10.0);

        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(Collections.singletonList(a));
        assertEquals(24*4 + 8*4 + 4*9, kcalCalculator(s), 0.001);
    }
    @Test
    public void computeRecipeSummary_zeroPercent_allZero() {
        Ingredient z = new Ingredient(3, 11, "QRCODE-Z", 0.0);
        z.setCarbohydrates100g(70.0);
        z.setProteins100g(15.0);
        z.setFat100g(5.0);
        z.setFibers100g(8.0);
        z.setSalt100g(2.0);

        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(Collections.singletonList(z));

        assertEquals(0.0, s.totalCarbohydrates, 0.001);
        assertEquals(0.0, s.totalProteins,      0.001);
        assertEquals(0.0, s.totalFat,           0.001);
        assertEquals(0.0, s.totalFibers,        0.001);
        assertEquals(0.0, s.totalSalt,          0.001);
        assertEquals(0.0, kcalCalculator(s),           0.001);
    }

    @Test
    public void computeRecipeSummary_hundredPercent_equalsPer100g() {
        Ingredient i = new Ingredient(4, 11, "QRCODE-100", 100.0);
        i.setCarbohydrates100g(55.0);
        i.setProteins100g(12.0);
        i.setFat100g(9.0);
        i.setFibers100g(4.0);
        i.setSalt100g(1.5);

        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(Collections.singletonList(i));

        assertEquals(55.0, s.totalCarbohydrates, 0.001);
        assertEquals(12.0, s.totalProteins,      0.001);
        assertEquals(9.0,  s.totalFat,           0.001);
        assertEquals(4.0,  s.totalFibers,        0.001);
        assertEquals(1.5,  s.totalSalt,          0.001);
        assertEquals(55*4 + 12*4 + 9*9, kcalCalculator(s), 0.001);
    }

    @Test
    public void computeRecipeSummary_mixTwo_accumulates() {
        Ingredient a = new Ingredient(5, 12, "QRCODE-A", 40.0);
        a.setCarbohydrates100g(50.0);
        a.setProteins100g(10.0);
        a.setFat100g(5.0);

        Ingredient b = new Ingredient(6, 12, "QRCODE-B", 30.0);
        b.setCarbohydrates100g(30.0);
        b.setProteins100g(20.0);
        b.setFat100g(10.0);

        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(Arrays.asList(a, b));

        assertEquals(29.0, s.totalCarbohydrates, 0.001);
        assertEquals(10.0, s.totalProteins,      0.001);
        assertEquals(5.0,  s.totalFat,           0.001);
        assertEquals(29*4 + 10*4 + 5*9, kcalCalculator(s), 0.001);
    }

    @Test
    public void computeRecipeSummary_fibersAndSalt_summed() {
        Ingredient a = new Ingredient(7, 13, "QRCODE-A", 25.0);
        a.setFibers100g(8.0);
        a.setSalt100g(1.2);

        Ingredient b = new Ingredient(8, 13, "QRCODE-B", 50.0);
        b.setFibers100g(4.0);
        b.setSalt100g(0.8);

        RecipeNutritionSummary s = NutritionCalculator.computeRecipeSummary(Arrays.asList(a, b));

        assertEquals(4.0, s.totalFibers, 0.001);
        assertEquals(0.7, s.totalSalt,   0.001);
    }




}
