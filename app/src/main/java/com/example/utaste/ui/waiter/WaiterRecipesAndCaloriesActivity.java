package com.example.utaste.ui.waiter;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.RecipeRepository;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.model.RecipePlusCalories;
import com.example.utaste.ui.adapters.RecipePlusCaloriesAdapter;

import java.util.List;

public class WaiterRecipesAndCaloriesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipePlusCaloriesAdapter adapter;
    private RecipeRepository repo;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        setContentView(R.layout.activity_waiter_recipes_calories);

        repo = new RecipeRepository(this);

        recyclerView = findViewById(R.id.recyclerViewRecipesCalories);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RecipePlusCaloriesAdapter();
        recyclerView.setAdapter(adapter);

        loadRecipesWithCalories();
    }

    private void loadRecipesWithCalories() {
        List<RecipePlusCalories> items = repo.getAllRecipePlusCalories();
        adapter.setItems(items);
    }
}