package com.example.utaste;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.utaste.data.DatabaseHelper;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.model.Ingredient;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class IngredientRepositoryDaoTests {

    private Context context;
    private IngredientRepository repo;
    private DatabaseHelper dbHelper;

    @Before
    public void setup() {
        context = ApplicationProvider.getApplicationContext();
        dbHelper = new DatabaseHelper(context);
        repo = new IngredientRepository(context);

        // Reset table before every test
        dbHelper.getWritableDatabase().execSQL("DELETE FROM ingredients");
    }
    @Test
    public void testInsertAndReadIngredientWithNutrition() {

        // On utilise TON vrai constructeur : (recipeId, qrCode, quantity)
        Ingredient ing = new Ingredient(1, "QR12345", 40.0);

        // On ajoute les infos nutritionnelles et le nom
        ing.setName("Banana");
        ing.setCarbohydrates100g(22.0);
        ing.setFat100g(0.3);
        ing.setProteins100g(1.2);
        ing.setFibers100g(2.6);
        ing.setSalt100g(0.01);

        // INSERT SQLite
        long id = repo.addIngredient(ing);
        assertTrue(id > 0);

        // READ via findFirstByQrCode (méthode EXISTANTE dans ton repo)
        Ingredient stored = repo.findFirstByQrCode("QR12345");
        assertNotNull(stored);

        // Vérifications
        assertEquals("Banana", stored.getName());
        assertEquals(22.0, stored.getCarbohydrates100g(), 0.0001);
        assertEquals(0.3, stored.getFat100g(), 0.0001);
        assertEquals(1.2, stored.getProteins100g(), 0.0001);
        assertEquals(2.6, stored.getFibers100g(), 0.0001);
        assertEquals(0.01, stored.getSalt100g(), 0.0001);
    }
    @Test
    public void testDeleteIngredient() {

        // Insert ingredient
        Ingredient ing = new Ingredient(1, "QRDEL1", 30.0);
        ing.setName("Pear");
        ing.setCarbohydrates100g(10.0);
        ing.setFat100g(0.1);
        ing.setProteins100g(0.2);
        ing.setFibers100g(3.0);
        ing.setSalt100g(0.01);

        long id = repo.addIngredient(ing);
        assertTrue(id > 0);

        // Ensure present
        Ingredient stored = repo.findFirstByQrCode("QRDEL1");
        assertNotNull(stored);

        // Delete
        int rows = repo.deleteIngredient(stored.getId());
        assertEquals(1, rows);

        // Ensure removed
        Ingredient removed = repo.findFirstByQrCode("QRDEL1");
        assertNull(removed);
    }
    @Test
    public void testFindFirstByQrCode_found() {

        // Insert ingredient
        Ingredient ing = new Ingredient(2, "QRFOUND", 60.0);
        ing.setName("Orange");
        ing.setCarbohydrates100g(12.0);
        ing.setFat100g(0.2);
        ing.setProteins100g(0.9);
        ing.setFibers100g(2.4);
        ing.setSalt100g(0.02);

        long id = repo.addIngredient(ing);
        assertTrue(id > 0);

        // Read by QR
        Ingredient stored = repo.findFirstByQrCode("QRFOUND");
        assertNotNull(stored);

        assertEquals("Orange", stored.getName());
        assertEquals(12.0, stored.getCarbohydrates100g(), 0.0001);
        assertEquals(0.2, stored.getFat100g(), 0.0001);
        assertEquals(0.9, stored.getProteins100g(), 0.0001);
        assertEquals(2.4, stored.getFibers100g(), 0.0001);
        assertEquals(0.02, stored.getSalt100g(), 0.0001);
    }
    @Test
    public void testFindFirstByQrCode_notFound() {

        // Aucun insert effectué ici
        Ingredient result = repo.findFirstByQrCode("UNKNOWN_QR");

        // Devrait être null
        assertNull(result);
    }
    @Test
    public void testFindByRecipeId_emptyList() {

        // Aucun ingrédient pour recipeId 999
        assertTrue(repo.findByRecipeId(999).isEmpty());
    }
    @Test
    public void testUpdateIngredientNutrition() {

        // Insert initial ingredient
        Ingredient ing = new Ingredient(1, "QRUPDATE", 50.0);
        ing.setName("Apple");
        ing.setCarbohydrates100g(14.0);
        ing.setFat100g(0.2);
        ing.setProteins100g(0.3);
        ing.setFibers100g(2.4);
        ing.setSalt100g(0.01);

        long id = repo.addIngredient(ing);
        assertTrue(id > 0);

        // Retrieve it
        Ingredient updated = repo.findFirstByQrCode("QRUPDATE");
        assertNotNull(updated);

        // Change nutrition + quantity
        updated.setCarbohydrates100g(30.0);
        updated.setFat100g(1.0);
        updated.setProteins100g(5.9);
        updated.setFibers100g(4.2);
        updated.setSalt100g(0.5);
        updated.setQuantity(80.0);

        // Update
        int rows = repo.updateIngredient(updated);
        assertEquals(1, rows);

        // Read again and verify update
        Ingredient stored = repo.findFirstByQrCode("QRUPDATE");
        assertNotNull(stored);

        assertEquals(30.0, stored.getCarbohydrates100g(), 0.0001);
        assertEquals(1.0, stored.getFat100g(), 0.0001);
        assertEquals(5.9, stored.getProteins100g(), 0.0001);
        assertEquals(4.2, stored.getFibers100g(), 0.0001);
        assertEquals(0.5, stored.getSalt100g(), 0.0001);
        assertEquals(80.0, stored.getQuantity(), 0.0001);
    }

}
