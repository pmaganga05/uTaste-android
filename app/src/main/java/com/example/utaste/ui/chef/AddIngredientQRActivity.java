package com.example.utaste.ui.chef;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.data.IngredientRepository;
import com.example.utaste.data.OpenFoodFactsManager;
import com.example.utaste.model.Ingredient;
import com.example.utaste.R;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;


public class AddIngredientQRActivity extends AppCompatActivity {

    private IngredientRepository ingredientRepo;
    private int recipeId;
    private OpenFoodFactsManager apiManager;


    // Launcher ZXing intégré
    private final ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    handleQRCodeResult(result.getContents());
                } else {
                    Toast.makeText(this, "Scan canceled", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ingredient_qr);

        ingredientRepo = new IngredientRepository(this);
        // prepare manager pour api nutrition
        apiManager = new OpenFoodFactsManager();


        recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "No recipe ID found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Lancer immédiatement le scanner
        launchQRScanner();
    }

    private void launchQRScanner() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Scan a product QR code");
        options.setCameraId(0); // 0 = caméra arrière
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setBarcodeImageEnabled(false);
        options.setCaptureActivity(CaptureActPortrait.class); // Mode portrait
        barcodeLauncher.launch(options);
    }

    // gere le code qr scanne et appelle l api
    // gere le code qr scanne et decide quoi faire
    private void handleQRCodeResult(String qrContent) {

        // on fait le travaille en arriere plan
        new Thread(() -> {
            try {
                // verifie si ingredient existe deja dans base locale
                Ingredient existing = ingredientRepo.findFirstByQrCode(qrContent);

                if (existing != null) {
                    // copie info nutrition et nom depuis ingredient existant
                    Ingredient ing = new Ingredient(recipeId, qrContent, existing.getQuantity());
                    ing.setName(existing.getName());
                    ing.setCarbohydrates100g(existing.getCarbohydrates100g());
                    ing.setFat100g(existing.getFat100g());
                    ing.setProteins100g(existing.getProteins100g());
                    ing.setFibers100g(existing.getFibers100g());
                    ing.setSalt100g(existing.getSalt100g());

                    long id = ingredientRepo.addIngredient(ing);

                    runOnUiThread(() -> {
                        if (id != -1) {
                            Toast.makeText(
                                    AddIngredientQRActivity.this,
                                    "Ingredient added from local database",
                                    Toast.LENGTH_SHORT
                            ).show();
                            setResult(Activity.RESULT_OK);
                        } else {
                            Toast.makeText(
                                    AddIngredientQRActivity.this,
                                    "Error saving ingredient",
                                    Toast.LENGTH_SHORT
                            ).show();
                            setResult(Activity.RESULT_CANCELED);
                        }
                        finish();
                    });

                } else {
                    // si pas en base locale on essaye l api mock
                    try {
                        OpenFoodFactsManager.NutritionInfo info =
                                apiManager.fetchNutrition(qrContent);

                        Ingredient ing = new Ingredient(recipeId, qrContent, 100.0);
                        apiManager.applyNutritionToIngredient(ing, info);

                        long id = ingredientRepo.addIngredient(ing);

                        runOnUiThread(() -> {
                            if (id != -1) {
                                Toast.makeText(
                                        AddIngredientQRActivity.this,
                                        "Ingredient added from nutrition API",
                                        Toast.LENGTH_SHORT
                                ).show();
                                setResult(Activity.RESULT_OK);
                            } else {
                                Toast.makeText(
                                        AddIngredientQRActivity.this,
                                        "Error saving ingredient",
                                        Toast.LENGTH_SHORT
                                ).show();
                                setResult(Activity.RESULT_CANCELED);
                            }
                            finish();
                        });

                    } catch (Exception apiEx) {
                        // ni base locale ni api mock on ouvre ecran saisie manuel
                        runOnUiThread(() -> {
                            openManualIngredientScreen(qrContent);
                        });
                    }
                }

            } catch (Exception ex) {

                // probleme generique on informe utilisateur
                runOnUiThread(() -> {
                    Toast.makeText(
                            AddIngredientQRActivity.this,
                            "Error while processing scanned ingredient",
                            Toast.LENGTH_SHORT
                    ).show();
                    setResult(Activity.RESULT_CANCELED);
                    finish();
                });
            }
        }).start();
    }

    // ouvre ecran pour entree manuelle ingredient
    private void openManualIngredientScreen(String qrContent) {
        android.content.Intent intent = new android.content.Intent(
                this,
                ManualIngredientActivity.class
        );
        intent.putExtra("recipeId", recipeId);
        intent.putExtra("qrCode", qrContent);
        startActivity(intent);
        finish();
    }



}
