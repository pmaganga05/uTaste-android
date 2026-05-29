package com.example.utaste.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.utaste.model.Ingredient;

import java.util.ArrayList;
import java.util.List;

public class IngredientRepository {
    private final DatabaseHelper dbHelper;

    public IngredientRepository(Context ctx) {
        this.dbHelper = new DatabaseHelper(ctx);
    }
    public IngredientRepository(DatabaseHelper helper){
        this.dbHelper = helper ;
    }

    // enregistre un ingredient dans la base
    public long addIngredient(Ingredient ingredient) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("recipe_id", ingredient.getRecipeId());
        values.put("qrCode", ingredient.getQrCode());
        values.put("name", ingredient.getName());
        values.put("quantity", ingredient.getQuantity());
        values.put("carbohydrates_100g", ingredient.getCarbohydrates100g());
        values.put("fat_100g", ingredient.getFat100g());
        values.put("proteins_100g", ingredient.getProteins100g());
        values.put("fibers_100g", ingredient.getFibers100g());
        values.put("salt_100g", ingredient.getSalt100g());


        long id = db.insert("ingredients", null, values);
        ingredient.setId((int) id);
        return id;
    }


    // met a jour les infos ingredient dans la base
    public int updateIngredient(Ingredient ingredient) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("recipe_id", ingredient.getRecipeId());
        values.put("qrCode", ingredient.getQrCode());
        values.put("name", ingredient.getName());
        values.put("quantity", ingredient.getQuantity());
        values.put("carbohydrates_100g", ingredient.getCarbohydrates100g());
        values.put("fat_100g", ingredient.getFat100g());
        values.put("proteins_100g", ingredient.getProteins100g());
        values.put("fibers_100g", ingredient.getFibers100g());
        values.put("salt_100g", ingredient.getSalt100g());

        return db.update(
                "ingredients",
                values,
                "id = ?",
                new String[]{String.valueOf(ingredient.getId())}
        );
    }


    public int deleteIngredient(int ingredientId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("ingredients", "id=?", new String[]{ String.valueOf(ingredientId) });
    }

    public int deleteByRecipeId(int recipeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("ingredients", "recipe_id=?", new String[]{ String.valueOf(recipeId) });
    }

    public List<Ingredient> findByRecipeId(int recipeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM ingredients WHERE recipe_id = ?", new String[]{ String.valueOf(recipeId) });
        List<Ingredient> out = new ArrayList<>();
        if (c.moveToFirst()) {
            do {
                Ingredient ing = new Ingredient(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("recipe_id")),
                        c.getString(c.getColumnIndexOrThrow("qrCode")),
                        c.getDouble(c.getColumnIndexOrThrow("quantity"))
                );

// ajout nouveaux champs nutrition
                ing.setName(
                        c.getString(c.getColumnIndexOrThrow("name"))
                );
                ing.setCarbohydrates100g(
                        c.getDouble(c.getColumnIndexOrThrow("carbohydrates_100g"))
                );
                ing.setFat100g(
                        c.getDouble(c.getColumnIndexOrThrow("fat_100g"))
                );
                ing.setProteins100g(
                        c.getDouble(c.getColumnIndexOrThrow("proteins_100g"))
                );
                ing.setFibers100g(
                        c.getDouble(c.getColumnIndexOrThrow("fibers_100g"))
                );
                ing.setSalt100g(
                        c.getDouble(c.getColumnIndexOrThrow("salt_100g"))
                );



                out.add(ing);
            } while (c.moveToNext());
        }
        c.close();
        return out;
    }
    public List<Ingredient> getIngredientsByRecipeId(int recipeId) {
        List<Ingredient> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM ingredients WHERE recipe_id=?", new String[]{ String.valueOf(recipeId) });
        if (cursor.moveToFirst()) {
            do {
                Ingredient ing = new Ingredient(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("recipe_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("qrCode")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("quantity"))
                );

// ajout nouveaux champs nutrition
                ing.setCarbohydrates100g(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("carbohydrates_100g"))
                );
                ing.setFat100g(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fat_100g"))
                );
                ing.setProteins100g(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("proteins_100g"))
                );
                ing.setFibers100g(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("fibers_100g"))
                );
                ing.setSalt100g(
                        cursor.getDouble(cursor.getColumnIndexOrThrow("salt_100g"))
                );

                list.add(ing);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // retourne un ingredient existant avec ce qr code si existe
    public Ingredient findFirstByQrCode(String qrCode) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Ingredient result = null;

        Cursor cursor = db.query(
                "ingredients",
                null,
                "qrCode = ?",
                new String[]{qrCode},
                null,
                null,
                null,
                "1"
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                Ingredient ing = new Ingredient(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("recipe_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("qrCode")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("quantity"))
                );

                ing.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                ing.setCarbohydrates100g(cursor.getDouble(cursor.getColumnIndexOrThrow("carbohydrates_100g")));
                ing.setFat100g(cursor.getDouble(cursor.getColumnIndexOrThrow("fat_100g")));
                ing.setProteins100g(cursor.getDouble(cursor.getColumnIndexOrThrow("proteins_100g")));
                ing.setFibers100g(cursor.getDouble(cursor.getColumnIndexOrThrow("fibers_100g")));
                ing.setSalt100g(cursor.getDouble(cursor.getColumnIndexOrThrow("salt_100g")));

                result = ing;
            }
            cursor.close();
        }

        return result;
    }



}
