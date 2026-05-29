package com.example.utaste.ui.waiter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.model.Recipe;

import java.util.ArrayList;
import java.util.List;

// adapter simple pour afficher les recettes au waiter
// un clic sur la ligne appelle le listener
public class WaiterRecipeAdapter extends RecyclerView.Adapter<WaiterRecipeAdapter.VH> {

    // interface pour signaler le clic sur une recette
    public interface OnRecipeClick {
        void onRecipeSelected(Recipe recipe);
    }

    private final List<Recipe> data = new ArrayList<>();
    private final OnRecipeClick listener;

    public WaiterRecipeAdapter(List<Recipe> initial, OnRecipeClick listener) {
        if (initial != null) {
            data.addAll(initial);
        }
        this.listener = listener;
    }

    // met a jour la liste quand les recettes changent
    public void submit(List<Recipe> items) {
        data.clear();
        if (items != null) {
            data.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waiter_recipe, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        final Recipe r = data.get(position);

        // affiche le nom de la recette
        holder.tvName.setText(r.getName());

        // petite description si disponible
        if (r.getDescription() != null && !r.getDescription().isEmpty()) {
            holder.tvDesc.setText(r.getDescription());
            holder.tvDesc.setVisibility(View.VISIBLE);
        } else {
            holder.tvDesc.setVisibility(View.GONE);
        }

        // clic sur toute la carte
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecipeSelected(r);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    // view holder pour chaque ligne
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvDesc;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWaiterRecipeName);
            tvDesc = itemView.findViewById(R.id.tvWaiterRecipeDesc);
        }
    }
}
