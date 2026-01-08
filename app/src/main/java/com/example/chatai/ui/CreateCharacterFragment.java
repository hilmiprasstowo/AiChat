package com.example.chatai.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.chatai.R;
import com.example.chatai.data.DataRepository;
import com.example.chatai.model.Character;
import com.example.chatai.utils.ImageUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CreateCharacterFragment extends Fragment {

    private EditText editName;
    private EditText editGenre;
    private EditText editPersonality;
    private EditText editBackstory;
    private Button buttonSave;
    private ImageView imagePreview;
    
    private Uri selectedImageUri;
    private String savedImagePath;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    // Show preview
                    Glide.with(this)
                         .load(selectedImageUri)
                         .circleCrop()
                         .into(imagePreview);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_character, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editName = view.findViewById(R.id.edit_name);
        editGenre = view.findViewById(R.id.edit_genre);
        editPersonality = view.findViewById(R.id.edit_personality);
        editBackstory = view.findViewById(R.id.edit_backstory);
        buttonSave = view.findViewById(R.id.button_save);
        imagePreview = view.findViewById(R.id.image_preview);

        imagePreview.setOnClickListener(v -> openImagePicker());

        buttonSave.setOnClickListener(v -> saveCharacter());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void saveCharacter() {
        String name = editName.getText().toString().trim();
        String genre = editGenre.getText().toString().trim();
        String personality = editPersonality.getText().toString().trim();
        String backstory = editBackstory.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editName.setError("Name is required");
            return;
        }
        
        // Save image to internal storage if selected
        if (selectedImageUri != null) {
            savedImagePath = ImageUtils.saveImageToInternalStorage(getContext(), selectedImageUri);
        }

        // Create character object
        Character newCharacter = new Character(name, backstory, genre, personality, savedImagePath);
        DataRepository.getInstance().addCharacter(newCharacter);

        Toast.makeText(getContext(), "Character Created!", Toast.LENGTH_SHORT).show();
        
        // Clear fields
        editName.setText("");
        editGenre.setText("");
        editPersonality.setText("");
        editBackstory.setText("");
        imagePreview.setImageResource(android.R.drawable.ic_menu_camera);
        selectedImageUri = null;
        savedImagePath = null;

        // Navigate back to Chat List
        BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_chat);
        }
    }
}