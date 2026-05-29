package com.example.utaste.ui.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.model.Recipe;
import com.example.utaste.ui.chef.EditRecipeActivity; // activité cible

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.VH> {

    public interface OnRecipeAction {
        void onEdit(Recipe r);
        void onDelete(Recipe r);
        void onAddIngredient(Recipe r);
        void onEditIngredient(Recipe r);
        void onRemoveIngredient(Recipe r);
    }

    private final List<Recipe> data = new ArrayList<>();
    private final OnRecipeAction listener;

    public RecipeAdapter(List<Recipe> initial, OnRecipeAction listener) {
        if (initial != null) data.addAll(initial);
        this.listener = listener;
    }

    public void submit(List<Recipe> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Recipe r = data.get(pos);

        h.tvName.setText(r.getName());
        h.tvDesc.setText(r.getDescription());

        try {
            if (r.getImageUri() != null && !r.getImageUri().isEmpty()) {
                h.ivImage.setImageURI(Uri.parse(r.getImageUri()));
            } else {
                h.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            h.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Gestion du bouton d’expansion
        h.btnExpand.setOnClickListener(v -> {
            if (h.layoutActions.getVisibility() == View.GONE) {
                h.layoutActions.setVisibility(View.VISIBLE);
                h.btnExpand.setImageResource(android.R.drawable.arrow_up_float);
            } else {
                h.layoutActions.setVisibility(View.GONE);
                h.btnExpand.setImageResource(android.R.drawable.arrow_down_float);
            }
        });

        // ⚡ ACTION : Ouvre l’écran d’édition
        h.btnEditRecipe.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EditRecipeActivity.class);
            intent.putExtra("recipeId", r.getId()); // 👈 clé corrigée
            v.getContext().startActivity(intent);
        });

        // Les autres actions (inchangées)
        h.btnDeleteRecipe.setOnClickListener(v -> listener.onDelete(r));
        h.btnAddIngredient.setOnClickListener(v -> listener.onAddIngredient(r));
        h.btnEditQty.setOnClickListener(v -> listener.onEditIngredient(r));
        h.btnRemoveIngredient.setOnClickListener(v -> listener.onRemoveIngredient(r));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvDesc;
        ImageButton btnExpand;
        LinearLayout layoutActions;
        Button btnEditRecipe, btnDeleteRecipe, btnAddIngredient, btnEditQty, btnRemoveIngredient;

        VH(@NonNull View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivImage);
            tvName = v.findViewById(R.id.tvName);
            tvDesc = v.findViewById(R.id.tvDescription);
            btnExpand = v.findViewById(R.id.btnExpand);
            layoutActions = v.findViewById(R.id.layoutActions);
            btnEditRecipe = v.findViewById(R.id.btnEditRecipe);
            btnDeleteRecipe = v.findViewById(R.id.btnDeleteRecipe);
            btnAddIngredient = v.findViewById(R.id.btnAddIngredient);
            btnEditQty = v.findViewById(R.id.btnEditQty);
            btnRemoveIngredient = v.findViewById(R.id.btnRemoveIngredient);
        }
    }
}
