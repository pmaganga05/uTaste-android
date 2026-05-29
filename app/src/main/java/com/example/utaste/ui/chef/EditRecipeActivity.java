package com.example.utaste.ui.chef;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Recipe;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class EditRecipeActivity extends AppCompatActivity {

    private static final String TAG = "EditRecipeActivity";

    private EditText etName, etDesc;
    private ImageView ivImage;
    private Button btnPickImage, btnSave;
    private RecipeRepository repo;
    private Recipe recipe;
    private String newImagePath; // chemin local

    /** copie une image choisie dans le stockage interne de l’app **/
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
            return dest.getAbsolutePath(); // renvoie chemin interne
        } catch (Exception e) {
            Log.e(TAG, "copyImageToInternalStorage failed", e);
            return null;
        }
    }

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String localPath = copyImageToInternalStorage(uri);
                    if (localPath != null) {
                        newImagePath = localPath;
                        ivImage.setImageURI(Uri.fromFile(new File(localPath)));
                    } else {
                        Toast.makeText(this, "Erreur lors de la copie de l’image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_recipe);

        etName = findViewById(R.id.etRecipeName);
        etDesc = findViewById(R.id.etRecipeDesc);
        ivImage = findViewById(R.id.ivRecipe);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSaveRecipe);
        repo = new RecipeRepository(this);

        int recipeId = getIntent().getIntExtra("recipeId", -1);
        if (recipeId == -1) {
            Toast.makeText(this, "Erreur : aucun ID reçu", Toast.LENGTH_LONG).show();
            return;
        }

        recipe = repo.getRecipeById(recipeId);
        if (recipe == null) {
            Toast.makeText(this, "Recette introuvable dans la base", Toast.LENGTH_LONG).show();
            return;
        }

        etName.setText(recipe.getName());
        etDesc.setText(recipe.getDescription());
        if (recipe.getImageUri() != null && !recipe.getImageUri().isEmpty()) {
            File f = new File(recipe.getImageUri());
            if (f.exists()) ivImage.setImageURI(Uri.fromFile(f));
            else ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        btnPickImage.setOnClickListener(v -> pickImage.launch("image/*"));

        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newDesc = etDesc.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Le nom est obligatoire", Toast.LENGTH_SHORT).show();
                etName.requestFocus();
                return;
            }

            recipe.setName(newName);
            recipe.setDescription(newDesc);
            if (newImagePath != null) recipe.setImageUri(newImagePath);

            try {
                int rows = repo.updateRecipe(recipe);
                if (rows > 0)
                    Toast.makeText(this, "Recette mise à jour", Toast.LENGTH_SHORT).show();
                else
                    Toast.makeText(this, "Aucune modification détectée", Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                Log.e(TAG, "updateRecipe failed", e);
                Toast.makeText(this, "Erreur de mise à jour", Toast.LENGTH_LONG).show();
            }
        });
    }
}
