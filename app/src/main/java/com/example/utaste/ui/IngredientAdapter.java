package com.example.utaste.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.model.Ingredient;

import java.util.ArrayList;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.VH> {

    public interface OnIngredientAction {
        void onEdit(Ingredient ing);
        void onDelete(Ingredient ing);
    }

    private final List<Ingredient> data = new ArrayList<>();
    private final OnIngredientAction listener;

    public IngredientAdapter(List<Ingredient> list, OnIngredientAction listener) {
        if (list != null) data.addAll(list);
        this.listener = listener;
    }

    public void submit(List<Ingredient> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Ingredient ing = data.get(position);
        h.tvQr.setText("QR: " + ing.getQrCode());
        h.tvQty.setText("Quantity: " + ing.getQuantity() + "%");

        h.btnEdit.setOnClickListener(v -> listener.onEdit(ing));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(ing));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvQr, tvQty;
        Button btnEdit, btnDelete;

        VH(@NonNull View v) {
            super(v);
            tvQr = v.findViewById(R.id.tvQr);
            tvQty = v.findViewById(R.id.tvQty);
            btnEdit = v.findViewById(R.id.btnEditIng);
            btnDelete = v.findViewById(R.id.btnDeleteIng);
        }
    }
}
