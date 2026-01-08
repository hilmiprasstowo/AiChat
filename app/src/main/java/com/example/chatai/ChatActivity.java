package com.example.chatai;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chatai.data.DataRepository;
import com.example.chatai.model.Character;
import com.example.chatai.model.Message;
import com.example.chatai.network.LLMService;
import com.example.chatai.ui.ChatAdapter;

import java.util.ArrayList;

public class ChatActivity extends AppCompatActivity implements ChatAdapter.OnMessageActionListener {

    private RecyclerView recyclerView;
    private ChatAdapter adapter;
    private EditText editMessage;
    private ImageButton buttonSend;
    private Character currentCharacter;
    private ImageView backButton;
    private ImageView characterImage;
    private boolean isGenerating = false;
    
    // Typing indicator views
    private LinearLayout layoutTypingIndicator;
    
    // Model loading views
    private LinearLayout layoutModelLoading;
    private ProgressBar progressModelLoad;
    private TextView textLoadingStatus;

    // Listener for model events
    private final LLMService.ModelStatusListener modelStatusListener = new LLMService.ModelStatusListener() {
        @Override
        public void onModelLoaded() {
            runOnUiThread(() -> {
                if (layoutModelLoading != null) {
                    layoutModelLoading.setVisibility(View.GONE);
                }
            });
        }

        @Override
        public void onModelLoadFailed(String error) {
            runOnUiThread(() -> {
                if (layoutModelLoading != null) {
                    layoutModelLoading.setVisibility(View.GONE);
                }
                Toast.makeText(ChatActivity.this, "Model Load Failed: " + error, Toast.LENGTH_LONG).show();
            });
        }

        @Override
        public void onModelLoadProgress(int percentage) {
            runOnUiThread(() -> {
                if (progressModelLoad != null && textLoadingStatus != null) {
                    progressModelLoad.setProgress(percentage);
                    textLoadingStatus.setText(percentage + "%");
                }
            });
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        String characterId = getIntent().getStringExtra("CHARACTER_ID");
        if (characterId != null) {
            currentCharacter = DataRepository.getInstance(this).getCharacterById(characterId);
        }

        if (currentCharacter == null) {
            Toast.makeText(this, "Character not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupViews();
        
        // Register listener for model status
        if (!LLMService.getInstance().isModelLoaded()) {
            layoutModelLoading.setVisibility(View.VISIBLE);
        }
        LLMService.getInstance().addModelStatusListener(modelStatusListener);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        LLMService.getInstance().removeModelStatusListener(modelStatusListener);
    }

    private void setupViews() {
        TextView nameText = findViewById(R.id.text_character_name_chat);
        nameText.setText(currentCharacter.getName());
        
        characterImage = findViewById(R.id.image_character_chat);
        if (currentCharacter.getImageUri() != null && !currentCharacter.getImageUri().isEmpty()) {
            Glide.with(this)
                 .load(currentCharacter.getImageUri())
                 .circleCrop()
                 .placeholder(android.R.drawable.ic_menu_gallery)
                 .into(characterImage);
        } else {
             characterImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        backButton = findViewById(R.id.button_back);
        backButton.setOnClickListener(v -> finish());
        
        // Find the loading layout views
        layoutModelLoading = findViewById(R.id.layout_model_loading);
        progressModelLoad = findViewById(R.id.progress_model_load);
        textLoadingStatus = findViewById(R.id.text_loading_status);

        recyclerView = findViewById(R.id.recycler_view_chat);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new ChatAdapter(this);
        adapter.setMessages(new ArrayList<>(currentCharacter.getMessages()));
        recyclerView.setAdapter(adapter);
        scrollToBottom();

        editMessage = findViewById(R.id.edit_message);
        buttonSend = findViewById(R.id.button_send);
        
        // Typing indicator initialization
        layoutTypingIndicator = findViewById(R.id.layout_typing_indicator);

        buttonSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        if (isGenerating) return; 

        String text = editMessage.getText().toString().trim();
        if (!text.isEmpty()) {
            // Check model loaded before sending
            if (!LLMService.getInstance().isModelLoaded()) {
                 Toast.makeText(this, "Please wait for the model to finish loading.", Toast.LENGTH_SHORT).show();
                 return;
            }

            // Lock UI
            isGenerating = true;
            buttonSend.setAlpha(0.5f);
            buttonSend.setEnabled(false);
            
            // Show Typing Indicator immediately
            layoutTypingIndicator.setVisibility(View.VISIBLE);

            Message userMessage = new Message(text, true);
            
            // Update Data
            currentCharacter.addMessage(userMessage);
            DataRepository.getInstance(this).updateCharacter(currentCharacter); 
            
            // Update UI
            adapter.addMessage(userMessage);
            editMessage.setText("");
            scrollToBottom();

            // Call LLM Service
            getLLMResponse();
        }
    }

    private void getLLMResponse() {
        LLMService.getInstance().generateResponse(currentCharacter, new LLMService.LLMCallback() {
            @Override
            public void onSuccess(String responseText) {
                runOnUiThread(() -> {
                    // Unlock UI
                    isGenerating = false;
                    buttonSend.setAlpha(1.0f);
                    buttonSend.setEnabled(true);
                    
                    // Hide Typing Indicator
                    layoutTypingIndicator.setVisibility(View.GONE);

                    Message aiMessage = new Message(responseText, false);
                    currentCharacter.addMessage(aiMessage);
                    DataRepository.getInstance(ChatActivity.this).updateCharacter(currentCharacter);
                    adapter.addMessage(aiMessage);
                    scrollToBottom();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    // Unlock UI
                    isGenerating = false;
                    buttonSend.setAlpha(1.0f);
                    buttonSend.setEnabled(true);
                    
                    // Hide Typing Indicator
                    layoutTypingIndicator.setVisibility(View.GONE);
                    
                    Toast.makeText(ChatActivity.this, "AI Error: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void scrollToBottom() {
        if (adapter.getItemCount() > 0) {
            recyclerView.smoothScrollToPosition(adapter.getItemCount() - 1);
        }
    }

    @Override
    public void onEditMessage(Message message, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Message");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setText(message.getText());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newText = input.getText().toString();
            message.setText(newText);
            DataRepository.getInstance(this).updateCharacter(currentCharacter); 
            adapter.notifyItemChanged(position);
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    @Override
    public void onDeleteMessage(Message message, int position) {
        currentCharacter.getMessages().remove(message);
        DataRepository.getInstance(this).updateCharacter(currentCharacter); 
        adapter.setMessages(new ArrayList<>(currentCharacter.getMessages()));
    }
}