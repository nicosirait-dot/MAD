package com.nico.gymmember;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_admin);
        findViewById(R.id.btnAddMembership).setOnClickListener(v -> addMembership());
        findViewById(R.id.btnAddProduct).setOnClickListener(v -> addProduct());
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            finish();
        });
    }

    private void addMembership() {
        String type = text(R.id.etType);
        String benefit = text(R.id.etBenefit);
        long discount = number(R.id.etDiscount);
        long fee = number(R.id.etFee);
        if (type.isEmpty() || benefit.isEmpty() || discount < 0 || discount > 100 || fee <= 0) {
            toast("Enter type, benefit and a discount from 0 to 100 and price");
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("type", type);
        data.put("benefit", benefit);
        data.put("discount", discount);
        data.put("price", fee);
        save("memberships", data);
    }

    private void addProduct() {
        String name = text(R.id.etProduct);
        long price = number(R.id.etPrice);
        if (name.isEmpty() || price <= 0) {
            toast("Enter a product name and price");
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("price", price);
        save("products", data);
    }

    private void save(String collection, Map<String, Object> data) {
        db.collection(collection).add(data)
            .addOnSuccessListener(r -> toast("Saved"))
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private String text(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }

    private long number(int id) {
        try {
            return Long.parseLong(text(id));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
