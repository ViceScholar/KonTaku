package com.example.mobilecontacts;

import java.io.Serializable;

public class Contact implements Serializable {
    private String id;
    private String name;
    private String phone;
    private String email;
    private String category;
    private boolean isFavorite;
    private String ownerId;

    // Default constructor required for calls to DataSnapshot.getValue(Contact.class)
    public Contact() {
    }

    public Contact(String id, String name, String phone, String email, String category, boolean isFavorite, String ownerId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.category = category;
        this.isFavorite = isFavorite;
        this.ownerId = ownerId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
}
