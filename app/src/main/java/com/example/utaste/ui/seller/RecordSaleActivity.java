package com.example.utaste.ui.seller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.DatabaseHelper;

// ecran pour permettre au waiter denregistrer une vente avec note et appreciation
public class RecordSaleActivity extends AppCompatActivity {

    // cle pour recevoir lid de la recette
    public static final String EXTRA_RECIPE_ID = "extra_recipe_id";

    // cle pour recevoir le nom de la recette
    public static final String EXTRA_RECIPE_NAME = "extra_recipe_name";

    private TextView textRecipeName;
    private RatingBar ratingNote;
    private EditText editAppreciation;
    private Button buttonSaveSale;

    private DatabaseHelper dbHelper;
    private long recipeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_sale);

        // helper pour acceder a la base de donnees
        dbHelper = new DatabaseHelper(this);

        // recupere les vues du layout
        textRecipeName = findViewById(R.id.text_recipe_name);
        ratingNote = findViewById(R.id.rating_note);
        editAppreciation = findViewById(R.id.edit_appreciation);
        buttonSaveSale = findViewById(R.id.button_save_sale);

        // lit les donnees envoyees par lecran precedent
        Intent intent = getIntent();
        recipeId = intent.getLongExtra(EXTRA_RECIPE_ID, -1L);
        String recipeName = intent.getStringExtra(EXTRA_RECIPE_NAME);

        // affiche le nom de la recette si present
        if (recipeName != null && !recipeName.isEmpty()) {
            textRecipeName.setText(recipeName);
        }

        // quand le waiter clique sur le bouton on essaie denregistrer la vente
        buttonSaveSale.setOnClickListener(view -> saveSale());
    }

    // methode qui lit les champs et enregistre la vente dans la base
    private void saveSale() {
        // verifie que lid de la recette est valide
        if (recipeId == -1L) {
            Toast.makeText(this, "Invalid recipe", Toast.LENGTH_SHORT).show();
            return;
        }

        // lit la note dans le rating bar
        float note = ratingNote.getRating();

        // lit le texte de lapreciation
        String appreciation = editAppreciation.getText().toString().trim();

        // verifie que la note est strictement positive
        if (note <= 0f) {
            Toast.makeText(this, "Please enter a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        // appelle le helper pour inserer la vente
        long saleId = dbHelper.insertSale(recipeId, note, appreciation);

        // si lid nest pas moins un alors linsertion a reussi
        if (saleId != -1L) {
            Toast.makeText(this, "Sale recorded successfully", Toast.LENGTH_SHORT).show();
            // ferme cet ecran et retourne en arriere
            finish();
        } else {
            Toast.makeText(this, "Error while recording sale", Toast.LENGTH_SHORT).show();
        }
    }
}
