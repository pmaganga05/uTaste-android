package com.example.utaste.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.health.connect.datatypes.NutritionRecord;
import android.util.Log;

import com.example.utaste.model.Ingredient;
import com.example.utaste.model.Recipe;
import com.example.utaste.model.RecipeNutritionSummary;
import com.example.utaste.model.RecipePlusCalories;

import java.util.ArrayList;
import java.util.List;

/** CRUD SQLite pour la table "recipes". */
public class RecipeRepository {
    private final DatabaseHelper dbHelper;
    private static final String TAG = "RecipeRepository";

    public RecipeRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long addRecipe(Recipe recipe) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = -1;
        try {
            ContentValues values = new ContentValues();
            values.put("name",        recipe.getName());
            values.put("description", recipe.getDescription());
            values.put("imageUri",    recipe.getImageUri());
            id = db.insert("recipes", null, values);
            Log.d(TAG, "addRecipe: id=" + id);
        } catch (Exception e) {
            Log.e(TAG, "addRecipe error", e);
        } finally {
            db.close();
        }
        return id;
    }

    public List<Recipe> getAllRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT id, name, description, imageUri FROM recipes", null);
            while (cursor.moveToNext()) {
                Recipe r = new Recipe(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("imageUri"))
                );
                recipes.add(r);
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllRecipes error", e);
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return recipes;
    }

    public int deleteRecipe(int recipeId) {
        int rows = 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            rows = db.delete("recipes", "id = ?", new String[]{ String.valueOf(recipeId) });
            Log.d(TAG, "deleteRecipe: id=" + recipeId + " rows=" + rows);
        } catch (Exception e) {
            Log.e(TAG, "deleteRecipe error", e);
        } finally {
            db.close();
        }
        return rows;
    }

    public Recipe getRecipeById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query("recipes", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        if (c != null && c.moveToFirst()) {
            Recipe r = new Recipe(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("description")),
                    c.getString(c.getColumnIndexOrThrow("imageUri"))
            );
            c.close();
            return r;
        }
        return null;
    }


    public int updateRecipe(Recipe recipe) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", recipe.getName());
        values.put("description", recipe.getDescription());
        values.put("imageUri", recipe.getImageUri());
        // retourne le nombre de lignes mises à jour
        return db.update("recipes", values, "id=?", new String[]{String.valueOf(recipe.getId())});
    }



    public Recipe getRecipeByName(String name) {
        Recipe r = null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT id, name, description, imageUri FROM recipes WHERE name = ?", new String[]{ name });
            if (c.moveToFirst()) {
                r = new Recipe(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getString(c.getColumnIndexOrThrow("imageUri"))
                );
            }
        } catch (Exception e) {
            Log.e(TAG, "getRecipeByName error", e);
        } finally {
            if (c != null) c.close();
            db.close();
        }
        return r;
    }

    public List<RecipePlusCalories> getAllRecipePlusCalories(){
        List<RecipePlusCalories> recipesPluscal= new ArrayList<>() ;
        IngredientRepository repo = new IngredientRepository(dbHelper) ;
        List<Recipe> recipes = getAllRecipes() ;
        for (Recipe recipe : recipes) {
            int recipeId = recipe.getId();
            List<Ingredient> ing = repo.getIngredientsByRecipeId(recipeId) ;
            RecipeNutritionSummary summary = NutritionCalculator.computeRecipeSummary(ing) ;
            double cals = Math.round(summary.getTotalCalories());
            RecipePlusCalories rPluscal = new RecipePlusCalories(recipeId, recipe.getName(),recipe.getDescription(),recipe.getImageUri(),cals);
            recipesPluscal.add(rPluscal) ;
        }
        return recipesPluscal ;
    }
}
