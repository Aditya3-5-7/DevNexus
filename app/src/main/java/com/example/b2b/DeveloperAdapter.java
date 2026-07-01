package com.example.b2b;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DeveloperAdapter extends RecyclerView.Adapter<DeveloperAdapter.ViewHolder> {

    private List<Developer> developerList;
    private List<Developer> filteredList;
    private OnDeveloperClickListener listener;

    public interface OnDeveloperClickListener {
        void onDeveloperClick(Developer developer);
    }

    public DeveloperAdapter(List<Developer> developerList, OnDeveloperClickListener listener) {
        this.developerList = developerList;
        this.filteredList = new ArrayList<>(developerList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_developer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Developer dev = filteredList.get(position);

        // Set name with initials for avatar
        holder.name.setText(dev.getName());
        holder.skills.setText(dev.getSkills());
        holder.rate.setText(dev.getRate());
        holder.rating.setText("⭐ " + dev.getRating());
        holder.description.setText(dev.getDescription());

        // Set avatar initials
        String initials = getInitials(dev.getName());
        holder.avatarText.setText(initials);

        // Verified badge
        if (dev.isVerified()) {
            holder.verifiedBadge.setVisibility(View.VISIBLE);
        } else {
            holder.verifiedBadge.setVisibility(View.GONE);
        }

        // Click listener for GitHub link
        holder.githubLink.setOnClickListener(v -> {
            if (dev.getGithub() != null && !dev.getGithub().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(dev.getGithub()));
                v.getContext().startActivity(intent);
            } else {
                android.widget.Toast.makeText(v.getContext(),
                        "No GitHub profile available",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        // Click listener for item - opens developer details
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeveloperClick(dev);
            }
        });
    }

    private String getInitials(String name) {
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0));
        } else if (parts.length == 1) {
            return String.valueOf(parts[0].charAt(0));
        }
        return "?";
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(developerList);
        } else {
            for (Developer dev : developerList) {
                if (dev.getName().toLowerCase().contains(text.toLowerCase()) ||
                        dev.getSkills().toLowerCase().contains(text.toLowerCase()) ||
                        dev.getDescription().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(dev);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView avatarText, name, skills, rate, rating, description, githubLink, verifiedBadge;
        CardView avatarCard;

        ViewHolder(View itemView) {
            super(itemView);
            avatarText = itemView.findViewById(R.id.devAvatarText);
            avatarCard = itemView.findViewById(R.id.devAvatarCard);
            name = itemView.findViewById(R.id.devName);
            skills = itemView.findViewById(R.id.devSkills);
            rate = itemView.findViewById(R.id.devRate);
            rating = itemView.findViewById(R.id.devRating);
            description = itemView.findViewById(R.id.devDescription);
            githubLink = itemView.findViewById(R.id.devGithubLink);
            verifiedBadge = itemView.findViewById(R.id.verifiedBadge);
        }
    }
}