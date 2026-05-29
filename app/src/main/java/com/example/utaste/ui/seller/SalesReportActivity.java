package com.example.utaste.ui.seller;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.utaste.R;
import com.example.utaste.data.DatabaseHelper;
import com.example.utaste.model.SalesReportItem;

import java.util.List;

public class SalesReportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Cacher la barre du haut (comme partout)
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        setContentView(R.layout.activity_sales_report);

        // Récupérer la RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recyclerSalesReport);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Charger les données depuis la BD
        DatabaseHelper db = new DatabaseHelper(this);
        List<SalesReportItem> items = db.getSalesReport();

        // Connecter l'adapter
        SalesReportAdapter adapter = new SalesReportAdapter(items);
        recyclerView.setAdapter(adapter);
    }
}
