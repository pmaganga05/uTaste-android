package com.example.utaste.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Ingredient;
import com.example.utaste.model.Recipe;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class RecipeFormActivity extends AppCompatActivity {
    private RecipeRepository repo;
    private IngredientRepository ingRepo;

    private EditText etName, etDesc;
    private TextInputLayout tilName;
    private ImageView ivImage;
    private Button btnSave, btnPickImage, btnAddIngredient;

    private Integer recipeId; // null => création
    private String currentImageUri;

    private EditText lastDialogQrField; // pour réinjecter le QR scanné

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String localPath = copyImageToInternalStorage(uri);
                    if (localPath != null) {
                        currentImageUri = localPath;
                        ivImage.setImageURI(Uri.fromFile(new File(localPath)));
                    } else {
                        Toast.makeText(this, "Erreur lors de la copie de l’image", Toast.LENGTH_SHORT).show();
                    }
                }
            });
    private String copyImageToInternalStorage(Uri sourceUri) {
        try {
            InputStream in = getContentResolver().openInputStream(sourceUri);
            File dir = new File(getFilesDir(), "recipes");
            if (!dir.exists()) dir.mkdirs();
            String fileName = "recipe_" + System.currentTimeMillis() + ".jpg";
            File dest = new File(dir, fileName);
            OutputStream out = new FileOutputStream(dest);
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            in.close();
            out.close();
            return dest.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_form);

        repo = new RecipeRepository(this);
        ingRepo = new IngredientRepository(this);

        etName = findViewById(R.id.etRecipeName);
        etDesc = findViewById(R.id.etRecipeDescription);
        tilName = findViewById(R.id.tilRecipeName);
        ivImage = findViewById(R.id.ivRecipeImage);
        btnSave = findViewById(R.id.btnSave);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);

        // mode édition ?
        if (getIntent() != null && getIntent().hasExtra("recipeId")) {
            recipeId = getIntent().getIntExtra("recipeId", -1);
            if (recipeId != -1) {
                Recipe r = repo.getRecipeById(recipeId);
                if (r != null) {
                    bindRecipeForm(r);
                }
            }
        }

        btnPickImage.setOnClickListener(v -> openLocalImagePicker());
        btnSave.setOnClickListener(v -> saveRecipe());
        btnAddIngredient.setOnClickListener(v -> {
            if (recipeId == null) {
                Toast.makeText(this, "Save the recipe first", Toast.LENGTH_SHORT).show();
            } else {
                openAddIngredientDialog();
            }
        });
    }

    private void bindRecipeForm(Recipe r) {
        etName.setText(r.getName());
        etDesc.setText(r.getDescription());
        currentImageUri = r.getImageUri();
        if (!TextUtils.isEmpty(currentImageUri)) {
            ivImage.setImageURI(Uri.parse(currentImageUri));
            ivImage.setTag(currentImageUri);
        }
    }

    private Recipe extractRecipeFromForm() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String image = currentImageUri;
        if (recipeId == null) {
            return new Recipe(name, desc, image);
        } else {
            Recipe r = new Recipe(recipeId, name, desc, image);
            return r;
        }
    }

    private void showValidationError(TextInputLayout til, String msg) {
        til.setError(msg);
        til.requestFocus();
    }

    private void openLocalImagePicker() {
        imagePicker.launch("image/*");
    }

    private void saveRecipe() {
        tilName.setError(null);
        if (TextUtils.isEmpty(etName.getText().toString().trim())) {
            showValidationError(tilName, "Recipe name is required");
            return;
        }
        Recipe r = extractRecipeFromForm();
        if (recipeId == null) {
            long id = repo.addRecipe(r);
            if (id > 0) {
                recipeId = (int) id;
                Toast.makeText(this, "Recipe created", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Create failed", Toast.LENGTH_SHORT).show();
            }
        } else {
            int n = repo.updateRecipe(r);
            if (n > 0) {
                Toast.makeText(this, "Recipe updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // --- Dialog + QR ---
    private void openAddIngredientDialog() {
        final android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        final EditText etQr = dialogView.findViewById(R.id.etQrCode);
        final EditText etQty = dialogView.findViewById(R.id.etQuantity);
        lastDialogQrField = etQr;

        dialogView.findViewById(R.id.btnScanQr).setOnClickListener(v -> startQrScan());

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Add Ingredient")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String qr = etQr.getText().toString().trim();
                    String qtyStr = etQty.getText().toString().trim();
                    if (qr.isEmpty() || qtyStr.isEmpty()) {
                        Toast.makeText(this, "QR and quantity required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double qty;
                    try { qty = Double.parseDouble(qtyStr); }
                    catch (NumberFormatException ex) {
                        Toast.makeText(this, "Quantity must be a number", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (qty < 0 || qty > 100) {
                        Toast.makeText(this, "Quantity must be 0..100", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Ingredient ing = new Ingredient(recipeId, qr, qty);
                    long id = ingRepo.addIngredient(ing);
                    if (id > 0) {
                        Toast.makeText(this, "Ingredient added", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Add failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void startQrScan() {
        new IntentIntegrator(this)
                .setPrompt("Scan ingredient QR code")
                .setOrientationLocked(false)
                .setBeepEnabled(false)
                .initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult res = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (res != null) {
            if (res.getContents() != null) {
                if (lastDialogQrField != null) {
                    lastDialogQrField.setText(res.getContents());
                }
                Toast.makeText(this, "QR: " + res.getContents(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
