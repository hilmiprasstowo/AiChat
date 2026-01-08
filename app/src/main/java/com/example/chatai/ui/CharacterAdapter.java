package com.example.chatai.ui;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chatai.ChatActivity;
import com.example.chatai.R;
import com.example.chatai.model.Character;

import java.util.ArrayList;
import java.util.List;

public class CharacterAdapter extends RecyclerView.Adapter<CharacterAdapter.CharacterViewHolder> {

    private List<Character> characters = new ArrayList<>();

    public void setCharacters(List<Character> characters) {
        this.characters = characters;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CharacterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_character, parent, false);
        return new CharacterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CharacterViewHolder holder, int position) {
        Character character = characters.get(position);
        holder.bind(character);
    }

    @Override
    public int getItemCount() {
        return characters.size();
    }

    class CharacterViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameText;
        private final TextView genreText;
        private final ImageView profileImage;

        public CharacterViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.text_name);
            genreText = itemView.findViewById(R.id.text_genre);
            profileImage = itemView.findViewById(R.id.image_profile);
        }

        public void bind(Character character) {
            nameText.setText(character.getName());
            genreText.setText(character.getGenre());
            
            if (character.getImageUri() != null) {
                Glide.with(itemView.getContext())
                        .load(character.getImageUri())
                        .circleCrop()
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(profileImage);
            } else {
                profileImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
            
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), ChatActivity.class);
                intent.putExtra("CHARACTER_ID", character.getId());
                itemView.getContext().startActivity(intent);
            });
        }
    }
}