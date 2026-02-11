package com.example.mobilecontacts;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class ContactDetailActivity extends AppCompatActivity {

    private Contact contact;
    private TextView tvName, tvCategory, tvAvatar, tvPhone, tvEmail, tvBack;
    private ImageView ivBack, ivDelete, ivEdit;
    private Button btnToggleFavorite;
    private LinearLayout btnCall, btnMessage, btnEmailAction;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);

        mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser().getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("contacts").child(userId);

        if (getIntent().hasExtra("contact")) {
            contact = (Contact) getIntent().getSerializableExtra("contact");
        } else {
            finish();
            return;
        }

        initViews();
        // Initial setup
        updateUI(contact);
        
        // Listen for updates (in case edit happens)
        listenForUpdates();

        setupActions();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvCategory = findViewById(R.id.tvCategory);
        tvAvatar = findViewById(R.id.tvAvatarLarge);
        tvPhone = findViewById(R.id.tvPhoneDetail);
        tvEmail = findViewById(R.id.tvEmailDetail);
        tvBack = findViewById(R.id.tvBack);
        ivBack = findViewById(R.id.ivBack);
        ivDelete = findViewById(R.id.ivDelete);
        ivEdit = findViewById(R.id.ivEdit);
        btnToggleFavorite = findViewById(R.id.btnToggleFavorite);
        btnCall = findViewById(R.id.btnCall);
        btnMessage = findViewById(R.id.btnMessage);
        btnEmailAction = findViewById(R.id.btnEmail);
    }

    private void updateUI(Contact c) {
        tvName.setText(c.getName());
        tvCategory.setText(c.getCategory());
        tvPhone.setText(c.getPhone());
        tvEmail.setText(c.getEmail());

        String initials = "";
        if (c.getName() != null && !c.getName().isEmpty()) {
            String[] parts = c.getName().split(" ");
            if (parts.length > 0) initials += parts[0].charAt(0);
            if (parts.length > 1) initials += parts[1].charAt(0);
        }
        tvAvatar.setText(initials.toUpperCase());
        GradientDrawable background = (GradientDrawable) tvAvatar.getBackground();
        background.setColor(getRandomColor()); // Persistent color would be better but random for now

        updateFavoriteButton(c.isFavorite());
    }
    
    // Listen for realtime updates to this specific contact
    private void listenForUpdates() {
        mDatabase.child(contact.getId()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Contact updatedContact = snapshot.getValue(Contact.class);
                if (updatedContact != null) {
                    updatedContact.setId(snapshot.getKey());
                    contact = updatedContact; // Update local object
                    updateUI(contact);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateFavoriteButton(boolean isFavorite) {
        if (isFavorite) {
            btnToggleFavorite.setText("Remove from Favorites");
            btnToggleFavorite.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.btn_star_big_on, 0, 0, 0);
        } else {
            btnToggleFavorite.setText("Add to Favorites");
            btnToggleFavorite.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.btn_star_big_off, 0, 0, 0);
        }
    }
    
    private int getRandomColor() {
        Random random = new Random();
        return Color.argb(255, random.nextInt(200), random.nextInt(200), random.nextInt(200));
    }

    private void setupActions() {
        View.OnClickListener closeListener = v -> finish();
        ivBack.setOnClickListener(closeListener);
        tvBack.setOnClickListener(closeListener);

        ivEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ContactDetailActivity.this, AddEditContactActivity.class);
            intent.putExtra("contact", contact);
            startActivity(intent);
        });

        ivDelete.setOnClickListener(v -> {
            mDatabase.child(contact.getId()).removeValue()
                    .addOnCompleteListener(task -> {
                        Toast.makeText(ContactDetailActivity.this, "Contact deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        });

        btnToggleFavorite.setOnClickListener(v -> {
            boolean newState = !contact.isFavorite();
            mDatabase.child(contact.getId()).child("favorite").setValue(newState);
            // UI update handled by listener
        });

        btnCall.setOnClickListener(v -> {
            if (contact.getPhone() != null && !contact.getPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + contact.getPhone()));
                startActivity(intent);
            }
        });

        btnMessage.setOnClickListener(v -> {
            if (contact.getPhone() != null && !contact.getPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("sms:" + contact.getPhone()));
                startActivity(intent);
            }
        });

        btnEmailAction.setOnClickListener(v -> {
            if (contact.getEmail() != null && !contact.getEmail().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + contact.getEmail()));
                startActivity(intent);
            }
        });
    }
}
