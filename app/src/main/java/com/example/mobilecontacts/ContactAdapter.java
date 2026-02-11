package com.example.mobilecontacts;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private List<Contact> contactList;
    private Context context;
    private OnContactClickListener listener;

    public interface OnContactClickListener {
        void onContactClick(Contact contact);
    }

    public ContactAdapter(Context context, List<Contact> contactList, OnContactClickListener listener) {
        this.context = context;
        this.contactList = contactList;
        this.listener = listener;
    }

    public void setFilteredList(List<Contact> filteredList) {
        this.contactList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contactList.get(position);
        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhone());
        holder.tvCategory.setText(contact.getCategory());
        
        // Show favorite icon if needed
        holder.ivFavorite.setVisibility(contact.isFavorite() ? View.VISIBLE : View.GONE);

        // Avatar
        String initials = "";
        if (contact.getName() != null && !contact.getName().isEmpty()) {
            String[] parts = contact.getName().split(" ");
            if (parts.length > 0) initials += parts[0].charAt(0);
            if (parts.length > 1) initials += parts[1].charAt(0);
        }
        holder.tvAvatar.setText(initials.toUpperCase());
        
        // Random color for avatar
        GradientDrawable background = (GradientDrawable) holder.tvAvatar.getBackground();
        background.setColor(getRandomColor());

        holder.itemView.setOnClickListener(v -> listener.onContactClick(contact));
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }
    
    private int getRandomColor() {
        Random random = new Random();
        return Color.argb(255, random.nextInt(256), random.nextInt(256), random.nextInt(256));
    }

    public static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvCategory, tvAvatar;
        ImageView ivFavorite; // Star icon

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}
