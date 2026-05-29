package com.example.utaste.ui.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.IngredientRepository;
import com.example.utaste.model.Ingredient;
import com.example.utaste.model.RecipePlusCalories;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipePlusCaloriesAdapter extends RecyclerView.Adapter<RecipePlusCaloriesAdapter.RecipeViewHolder> {

    private List<RecipePlusCalories> rPlusCals = new ArrayList<>();

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView textRecipeName;
        TextView textRecipeCals;
        Spinner spinnerNutritionSummary;
        ImageView imageRecipe;
        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            textRecipeName = itemView.findViewById(R.id.textRecipeName);
            textRecipeCals = itemView.findViewById(R.id.textRecipeCals);
            spinnerNutritionSummary = itemView.findViewById(R.id.spinnerNutritionSummary);
            imageRecipe = itemView.findViewById(R.id.ivImage);

        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<RecipePlusCalories> items) {
        if (items != null) {
            rPlusCals = items;
        } else {
            rPlusCals = new ArrayList<>();
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.waiter_item_recipe_calorie, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {

        RecipePlusCalories item = rPlusCals.get(position);
        holder.textRecipeName.setText(item.getName());

        String caloriesText = String.format(Locale.getDefault(), "%.0f kcal", item.getTotalCalories());
        holder.textRecipeCals.setText(caloriesText);

        String imageUriString = item.getImageUri();
        if (imageUriString != null && !imageUriString.isEmpty()) {
            Uri imageUri = Uri.parse(imageUriString);
            holder.imageRecipe.setImageURI(imageUri);
        }

        Context context = holder.itemView.getContext();
        NutritionTotals t = calculateNutritionForRecipe((int) item.getId(), context);

        List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("<b>Nutritional Summary</b>");
        spinnerItems.add("<b>Calories :</b> " + item.getTotalCalories() + " kcal");

        spinnerItems.add("<b>Fat :</b> " + t.totalFat + " g");
        spinnerItems.add("<b>Carbohydrates :</b> " + t.totalCarbs + " g");
        spinnerItems.add("Fibers : " + t.totalFibers + " g");

        spinnerItems.add("<b>Protein :</b> " + t.totalProtein + " g");
        spinnerItems.add("<b>Salt : </b> " + t.totalSalt + " g");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(
                holder.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                spinnerItems
        ) {
            @Override
            public View getView(int pos, View convertView, ViewGroup parent) {
                View view = super.getView(pos, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                tv.setText("");
                return view;
            }

            @Override
            public View getDropDownView(int pos, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(pos, convertView, parent);

                TextView tv = view.findViewById(android.R.id.text1);
                tv.setText(HtmlCompat.fromHtml(spinnerItems.get(pos), HtmlCompat.FROM_HTML_MODE_LEGACY));

                return view;
            }
        };

        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinnerNutritionSummary.setAdapter(spinnerAdapter);
    }

    @Override
    public int getItemCount() {
        return rPlusCals.size();
    }

    private static class NutritionTotals {
        double totalFat;
        double totalCarbs;
        double totalProtein;
        double totalFibers;
        double totalSalt;
    }

    private NutritionTotals calculateNutritionForRecipe(int recipeId, Context context) {
        NutritionTotals totals = new NutritionTotals();
        IngredientRepository ingRepo = new IngredientRepository(context);
        List<Ingredient> ingredients = ingRepo.getIngredientsByRecipeId(recipeId);

        for (Ingredient ingredient : ingredients) {
            double quantityInGrams = ingredient.getQuantity();
            double factor = quantityInGrams / 100.0;

            totals.totalFat += ingredient.getFat100g() * factor;
            totals.totalCarbs += ingredient.getCarbohydrates100g() * factor;
            totals.totalProtein += ingredient.getProteins100g() * factor;
            totals.totalFibers += ingredient.getFibers100g() * factor;
            totals.totalSalt += ingredient.getSalt100g() * factor;
        }
        totals.totalFat = Math.round(totals.totalFat * 10) / 10.0;
        totals.totalCarbs = Math.round(totals.totalCarbs * 10) / 10.0;
        totals.totalProtein = Math.round(totals.totalProtein * 10) / 10.0;
        totals.totalFibers = Math.round(totals.totalFibers * 10) / 10.0;
        totals.totalSalt = Math.round(totals.totalSalt * 10) / 10.0;

        return totals;
    }
}