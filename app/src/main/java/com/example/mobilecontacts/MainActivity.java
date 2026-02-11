package com.example.mobilecontacts;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private List<Contact> paramContactList; // Full list from DB
    private List<Contact> displayContactList; // Filtered list

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private EditText etSearch;
    private ChipGroup chipGroup;
    private ImageView ivLogout;
    private FloatingActionButton fabAdd;
    private TextView tvUserEmail;

    private String currentCategoryFilter = "All"; // "All", "Favorites", "Work", "Personal", "Family"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("contacts").child(userId);
        mDatabase.keepSynced(true);

        // Init views
        recyclerView = findViewById(R.id.recyclerView);
        etSearch = findViewById(R.id.etSearch);
        chipGroup = findViewById(R.id.chipGroup);
        ivLogout = findViewById(R.id.ivLogout);
        fabAdd = findViewById(R.id.fabAdd);
        tvUserEmail = findViewById(R.id.tvUserEmail);

        // Display the connected user's email
        if (mAuth.getCurrentUser().getEmail() != null) {
            tvUserEmail.setText(mAuth.getCurrentUser().getEmail());
        }

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        paramContactList = new ArrayList<>();
        displayContactList = new ArrayList<>();
        adapter = new ContactAdapter(this, displayContactList, contact -> {
            Intent intent = new Intent(MainActivity.this, ContactDetailActivity.class);
            intent.putExtra("contact", contact);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Data Loading
        loadContacts();

        // Search Logic
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Filter Logic
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == -1) {
                // If nothing selected, default to All
                currentCategoryFilter = "All";
            } else {
                Chip chip = findViewById(checkedId);
                if (chip != null) {
                    currentCategoryFilter = chip.getText().toString();
                }
            }
            filter(etSearch.getText().toString());
        });

        // Add Contact
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddEditContactActivity.class));
        });

        // Logout
        ivLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void loadContacts() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                paramContactList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Contact contact = ds.getValue(Contact.class);
                    if (contact != null) {
                        contact.setId(ds.getKey()); // Ensure ID matches key
                        paramContactList.add(contact);
                    }
                }
                // Apply current filters
                filter(etSearch.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load contacts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filter(String query) {
        String lowerQuery = query.toLowerCase().trim();
        List<Contact> filtered = new ArrayList<>();

        for (Contact c : paramContactList) {
            boolean matchesSearch = c.getName().toLowerCase().contains(lowerQuery) ||
                    (c.getPhone() != null && c.getPhone().contains(lowerQuery));

            boolean matchesCategory = true;
            if (currentCategoryFilter.equals("Favorites")) {
                matchesCategory = c.isFavorite();
            } else if (!currentCategoryFilter.equals("All")) {
                matchesCategory = currentCategoryFilter.equalsIgnoreCase(c.getCategory());
            }

            if (matchesSearch && matchesCategory) {
                filtered.add(c);
            }
        }

        displayContactList.clear();
        displayContactList.addAll(filtered);
        adapter.notifyDataSetChanged();
    }
}
