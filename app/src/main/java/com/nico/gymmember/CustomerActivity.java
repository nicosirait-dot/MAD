package com.nico.gymmember;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Locale;

public class CustomerActivity extends AppCompatActivity {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_customer);
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            auth.signOut();
            finish();
        });
        loadProfile();
        loadPackages();
    }

    private void loadProfile() {
        db.collection("users").document(auth.getCurrentUser().getUid()).get()
            .addOnSuccessListener(user -> {
                String id = user.getString("membershipId");
                if (id == null || id.isEmpty()) {
                    showProfile(user, "Non-member", "-", 0);
                } else {
                    db.collection("memberships").document(id).get()
                        .addOnSuccessListener(m -> {
                            Long d = m.getLong("discount");
                            showProfile(user, m.getString("type"), m.getString("benefit"),
                                    d == null ? 0 : d);
                        })
                        .addOnFailureListener(e -> toast(e.getMessage()));
                }
            })
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void showProfile(DocumentSnapshot user, String type, String benefit, long discount) {
        ((TextView) findViewById(R.id.tvProfile)).setText(
                "Name: " + user.getString("name")
                + "\nEmail: " + user.getString("email")
                + "\nMembership: " + type
                + "\nBenefit: " + benefit
                + "\nDiscount: " + discount + "%");
        loadProducts(discount);
    }

    private void loadPackages() {
        db.collection("memberships").get()
            .addOnSuccessListener(result -> {
                LinearLayout box = findViewById(R.id.boxPackages);
                for (DocumentSnapshot m : result) {
                    addCard(box, R.drawable.img_dumbbell, m.getString("type")
                            + "\n" + rupiah(m.getLong("price")) + " / month"
                            + "\nDiscount " + m.getLong("discount") + "%"
                            + "\n" + m.getString("benefit"));
                }
            })
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private void loadProducts(long discount) {
        db.collection("products").get()
            .addOnSuccessListener(result -> {
                LinearLayout box = findViewById(R.id.boxProducts);
                for (DocumentSnapshot p : result) {
                    long price = p.getLong("price");
                    String member = discount > 0
                            ? rupiah(price * (100 - discount) / 100) : "members only";
                    addCard(box, imageFor(p.getString("name")), p.getString("name")
                            + "\nNormal price: " + rupiah(price)
                            + "\nMember price: " + member);
                }
            })
            .addOnFailureListener(e -> toast(e.getMessage()));
    }

    private int imageFor(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("whey")) return R.drawable.img_whey;
        if (n.contains("glove")) return R.drawable.img_gloves;
        if (n.contains("bottle")) return R.drawable.img_bottle;
        return R.drawable.img_dumbbell;
    }

    private void addCard(LinearLayout box, int image, String text) {
        View card = getLayoutInflater().inflate(R.layout.item_card, box, false);
        ((ImageView) card.findViewById(R.id.ivItem)).setImageResource(image);
        ((TextView) card.findViewById(R.id.tvItem)).setText(text);
        box.addView(card);
    }

    private String rupiah(long value) {
        return "Rp " + String.format(new Locale("id", "ID"), "%,d", value);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
