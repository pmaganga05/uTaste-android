package com.example.utaste.ui.seller;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.model.SalesReportItem;

import java.util.List;

public class SalesReportAdapter extends RecyclerView.Adapter<SalesReportAdapter.ViewHolder> {

    private List<SalesReportItem> items;

    public SalesReportAdapter(List<SalesReportItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sales_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SalesReportItem item = items.get(position);

        holder.recipeName.setText(item.recipeName);
        holder.totalSales.setText("Total Sales: " + item.totalSales);
        holder.avgRating.setText("Average Rating: " + String.format("%.2f", item.avgRating));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView recipeName, totalSales, avgRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            recipeName = itemView.findViewById(R.id.itemRecipeName);
            totalSales = itemView.findViewById(R.id.itemTotalSales);
            avgRating = itemView.findViewById(R.id.itemAvgRating);
        }
    }
}

