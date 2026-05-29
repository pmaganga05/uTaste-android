package com.example.utaste.ui.waiter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.model.Recipe;
import com.example.utaste.ui.seller.RecordSaleActivity;

import java.util.List;

// ecran qui montre la liste des recettes pour le waiter
// quand on clique sur une recette on ouvre l ecran pour enregistrer une vente
public class WaiterRecipeListActivity extends AppCompatActivity implements WaiterRecipeAdapter.OnRecipeClick {

    private RecipeRepository recipeRepository;
    private WaiterRecipeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waiter_recipe_list);

        // cree le repo pour lire les recettes en base
        recipeRepository = new RecipeRepository(this);

        // configure le recycler view
        RecyclerView rv = findViewById(R.id.rvWaiterRecipes);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // charge toutes les recettes au demarrage
        List<Recipe> items = recipeRepository.getAllRecipes();
        adapter = new WaiterRecipeAdapter(items, this);
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // recharge la liste quand on revient sur l ecran
        if (adapter != null && recipeRepository != null) {
            adapter.submit(recipeRepository.getAllRecipes());
        }
    }

    // callback quand le waiter choisit une recette
    @Override
    public void onRecipeSelected(Recipe recipe) {
        if (recipe == null) {
            Toast.makeText(this, "Recette invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        // ouvre l ecran RecordSaleActivity avec id et nom de la recette
        Intent i = new Intent(this, RecordSaleActivity.class);
        i.putExtra(RecordSaleActivity.EXTRA_RECIPE_ID, (long) recipe.getId());
        i.putExtra(RecordSaleActivity.EXTRA_RECIPE_NAME, recipe.getName());
        startActivity(i);
    }
}
