package com.example.utaste.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.utaste.R;
import com.example.utaste.data.WaiterRepository;
import com.example.utaste.model.Waiter;

import java.util.ArrayList;
import java.util.List;

public class AdminManageWaitersActivity extends AppCompatActivity {
    // Mot de passe par defaut
    private static final String DEFAULT_WAITER_PWD = "waiter-pwd";

    // Vues
    private EditText etEmail, etFirst, etLast;
    private ArrayAdapter<String> adapter;
    private final List<String> items = new ArrayList<>();

    private WaiterRepository waiterRepo;

    @Override protected void onCreate(Bundle savedInstanceState) {
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_waiters);

        waiterRepo = new WaiterRepository(this);

        etEmail = findViewById(R.id.etEmail);
        etFirst = findViewById(R.id.etFirst);
        etLast  = findViewById(R.id.etLast);

        ListView list = findViewById(R.id.listWaiters);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        list.setAdapter(adapter);

        list.setOnItemClickListener((p, v, pos, id) -> {
            String line = items.get(pos);
            int idx = line.indexOf(" ");
            String email = idx > 0 ? line.substring(0, idx) : line;
            etEmail.setText(email);
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> createWaiter());
        findViewById(R.id.btnUpdate).setOnClickListener(v -> updateWaiter());
        findViewById(R.id.btnDelete).setOnClickListener(v -> deleteWaiter());

        refreshList();
    }

    private void createWaiter() {
        String email = norm(etEmail.getText());
        String first = norm(etFirst.getText());
        String last  = norm(etLast.getText());

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Invalid email");
            return;
        }
        if (waiterRepo.existsByEmail(email)) {
            toast("Email already exists");
            return;
        }

        boolean ok = waiterRepo.addWaiter(email, first, last);
        if (!ok) {
            toast("Creation failed");
            return;
        }

        toast("Waiter created pwd " + DEFAULT_WAITER_PWD);
        refreshList();
        clearInputs();
    }

    private void updateWaiter() {
        String email = norm(etEmail.getText());
        String first = norm(etFirst.getText());
        String last  = norm(etLast.getText());

        if (!waiterRepo.existsByEmail(email)) {
            toast("Waiter not found");
            return;
        }

        boolean ok = waiterRepo.updateNames(email, first, last);
        toast(ok ? "Waiter updated" : "Update failed");
        if (ok) refreshList();
    }

    private void deleteWaiter() {
        String email = norm(etEmail.getText());
        if (!waiterRepo.existsByEmail(email)) {
            toast("Waiter not found");
            return;
        }
        waiterRepo.deleteWaiter(email);
        toast("Waiter deleted");
        refreshList();
        clearInputs();
    }

    private void refreshList() {
        items.clear();
        for (Waiter w : waiterRepo.getAllWaiters()) {
            items.add(w.email + " – " + safe(w.firstName) + " " + safe(w.lastName));
        }
        adapter.notifyDataSetChanged();
    }

    private static String norm(CharSequence cs){ return cs==null? "" : cs.toString().trim(); }
    private static String safe(String s){ return s==null? "" : s; }
    private void clearInputs(){ etEmail.setText(""); etFirst.setText(""); etLast.setText(""); }
    private void toast(String m){ Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
