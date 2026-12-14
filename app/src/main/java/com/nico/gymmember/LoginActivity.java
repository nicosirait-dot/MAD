package com.nico.gymmember;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_login);
        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.btnRegCustomer).setOnClickListener(v -> openRegister("customer"));
        findViewById(R.id.btnRegAdmin).setOnClickListener(v -> openRegister("admin"));
    }

    private void openRegister(String role) {
        startActivity(new Intent(this, RegisterActivity.class).putExtra("role", role));
    }

    private void login() {
        String email = ((EditText) findViewById(R.id.etEmail)).getText().toString().trim();
        String pass = ((EditText) findViewById(R.id.etPassword)).getText().toString();
        if (email.isEmpty() || pass.isEmpty()) {
            toast("Email and password are required");
            return;
        }
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener(r -> db.collection("users").document(r.getUser().getUid()).get()
                .addOnSuccessListener(doc -> {
                    Class<?> next = "admin".equals(doc.getString("role"))
                            ? AdminActivity.class : CustomerActivity.class;
                    startActivity(new Intent(this, next));
                })
                .addOnFailureListener(e -> toast(e.getMessage())))
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
