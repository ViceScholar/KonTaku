package com.example.mobilecontacts;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddEditContactActivity extends AppCompatActivity {

    private EditText etName, etPhone, etEmail;
    private Button btnSave;
    private ImageView ivBack;
    private TextView tvTitle;
    private ChipGroup chipGroupCategory;
    
    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    
    private Contact contactToEdit;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_contact);

        mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser().getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("contacts").child(userId);

        initViews();
        
        // Check for Intent extras
        if (getIntent().hasExtra("contact")) {
            contactToEdit = (Contact) getIntent().getSerializableExtra("contact");
            isEditMode = true;
            setupEditMode();
        }

        btnSave.setOnClickListener(v -> saveContact());
        ivBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);
        ivBack = findViewById(R.id.ivBack);
        tvTitle = findViewById(R.id.tvTitle);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);
    }

    private void setupEditMode() {
        tvTitle.setText("Edit Contact");
        etName.setText(contactToEdit.getName());
        etPhone.setText(contactToEdit.getPhone());
        etEmail.setText(contactToEdit.getEmail());
        
        // Select correct chip
        String category = contactToEdit.getCategory();
        if (category != null) {
            for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
                Chip chip = (Chip) chipGroupCategory.getChildAt(i);
                if (chip.getText().toString().equalsIgnoreCase(category)) {
                    chip.setChecked(true);
                    break;
                }
            }
        }
    }

    private void saveContact() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone is required");
            return;
        }
        
        // Get Category
        String category = "Personal"; // Default
        int checkedChipId = chipGroupCategory.getCheckedChipId();
        if (checkedChipId != -1) {
            Chip chip = findViewById(checkedChipId);
            category = chip.getText().toString();
        }

        String contactId;
        if (isEditMode) {
            contactId = contactToEdit.getId();
        } else {
            contactId = mDatabase.push().getKey();
        }

        Contact contact = new Contact(
                contactId, 
                name, 
                phone, 
                email, 
                category, 
                isEditMode ? contactToEdit.isFavorite() : false, 
                mAuth.getCurrentUser().getUid()
        );

        if (contactId != null) {
            mDatabase.child(contactId).setValue(contact)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(AddEditContactActivity.this, "Contact saved", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AddEditContactActivity.this, "Failed to save", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}
