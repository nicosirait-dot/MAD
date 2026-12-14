package com.nico.gymmember;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final List<String> names = new ArrayList<>();
    private final List<String> ids = new ArrayList<>();
    private String role;
    private Spinner spinner;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_register);
        role = getIntent().getStringExtra("role");
        spinner = findViewById(R.id.spMembership);
        ((TextView) findViewById(R.id.tvTitle)).setText("Register " + role);

        if ("admin".equals(role)) {
            findViewById(R.id.tvLabel).setVisibility(View.GONE);
            spinner.setVisibility(View.GONE);
        } else {
            loadMemberships();
        }
        findViewById(R.id.btnSave).setOnClickListener(v -> register());
    }

    private void loadMemberships() {
        names.add("Non-member");
        ids.add("");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names);
        spinner.setAdapter(adapter);
        db.collection("memberships").get()
            .addOnSuccessListener(result -> {
                for (DocumentSnapshot d : result) {
                    names.add(d.getString("type") + " - Rp " + d.getLong("price")
                            + "/month (" + d.getLong("discount") + "% off)");
                    ids.add(d.getId());
                }
                adapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void register() {
        String name = text(R.id.etName);
        String email = text(R.id.etEmail);
        String pass = text(R.id.etPassword);
        if (name.isEmpty() || email.isEmpty() || pass.length() < 6) {
            toast("Fill in all fields. Password needs 6+ characters");
            return;
        }
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener(r -> {
                Map<String, Object> user = new HashMap<>();
                user.put("name", name);
                user.put("email", email);
                user.put("role", role);
                user.put("membershipId",
                        "admin".equals(role) ? "" : ids.get(spinner.getSelectedItemPosition()));
                db.collection("users").document(r.getUser().getUid()).set(user)
                    .addOnSuccessListener(x -> {
                        auth.signOut();
                        toast("Registered. Please log in");
                        finish();
                    })
                    .addOnFailureListener(e -> toast(e.getMessage()));
            })
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private String text(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
