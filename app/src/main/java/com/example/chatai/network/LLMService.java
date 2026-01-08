package com.example.chatai.network;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.chatai.model.Character;
import com.example.chatai.model.Message;
// MediaPipe Imports
import com.google.mediapipe.tasks.genai.llminference.LlmInference;
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LLMService {

    private static final String TAG = "LLMService";
    private static final String MODEL_FILENAME = "gemma-3-1b-it-q4_0.gguf"; 
    
    private static LLMService instance;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    
    // MediaPipe Engine
    private LlmInference llmInference;
    
    private String modelPath = null;
    private boolean isModelLoaded = false;
    private boolean isModelLoading = false;

    // Listeners for model status
    public interface ModelStatusListener {
        void onModelLoaded();
        void onModelLoadFailed(String error);
        void onModelLoadProgress(int percentage); 
    }
    private List<ModelStatusListener> statusListeners = new ArrayList<>();

    private LLMService() {}

    public static synchronized LLMService getInstance() {
        if (instance == null) {
            instance = new LLMService();
        }
        return instance;
    }

    public boolean isModelLoaded() {
        return isModelLoaded;
    }

    public void addModelStatusListener(ModelStatusListener listener) {
        if (isModelLoaded) {
            listener.onModelLoaded();
        }
        statusListeners.add(listener);
    }
    
    public void removeModelStatusListener(ModelStatusListener listener) {
        statusListeners.remove(listener);
    }
    
    private void notifyModelLoaded() {
        new Handler(Looper.getMainLooper()).post(() -> {
            for (ModelStatusListener listener : statusListeners) {
                listener.onModelLoaded();
            }
        });
    }

    private void notifyModelLoadFailed(String error) {
        new Handler(Looper.getMainLooper()).post(() -> {
            for (ModelStatusListener listener : statusListeners) {
                listener.onModelLoadFailed(error);
            }
        });
    }

    private void notifyModelLoadProgress(int percentage) {
        new Handler(Looper.getMainLooper()).post(() -> {
            for (ModelStatusListener listener : statusListeners) {
                listener.onModelLoadProgress(percentage);
            }
        });
    }

    public interface LLMCallback {
        void onSuccess(String responseText);
        void onError(String error);
    }

    public void setupModel(Context context) {
        if (isModelLoaded || isModelLoading) return; 
        isModelLoading = true;

        executorService.execute(() -> {
            try {
                File file = new File(context.getFilesDir(), MODEL_FILENAME);
                
                // Diagnostic: Log Asset Size
                try {
                    AssetFileDescriptor fd = context.getAssets().openFd(MODEL_FILENAME);
                    Log.d(TAG, "Found asset " + MODEL_FILENAME + ", size: " + fd.getLength() + " bytes");
                    fd.close();
                } catch (Exception e) {
                    Log.e(TAG, "Asset check failed (Did you add aaptOptions noCompress?): " + e.getMessage());
                }

                if (!file.exists()) {
                    Log.d(TAG, "Copying model from assets...");
                    copyAssetToFile(context, MODEL_FILENAME, file);
                } else {
                    Log.d(TAG, "Model file exists at " + file.getAbsolutePath() + ", size: " + file.length());
                }
                
                modelPath = file.getAbsolutePath();
                
                notifyModelLoadProgress(100); 
                Log.d(TAG, "Initializing MediaPipe LlmInference...");
                
                LlmInferenceOptions options = LlmInferenceOptions.builder()
                        .setModelPath(modelPath)
                        .setMaxTokens(512)
                        .setTopK(40)
                        .setTemperature(0.7f)
                        .setRandomSeed(101)
                        .build();

                llmInference = LlmInference.createFromOptions(context, options);
                
                isModelLoaded = true;
                isModelLoading = false;
                Log.d(TAG, "Model Loaded Successfully");
                notifyModelLoaded();
                
            } catch (Exception e) {
                Log.e(TAG, "Failed to setup model", e);
                isModelLoaded = false;
                isModelLoading = false;
                notifyModelLoadFailed(e.getMessage());
            }
        });
    }

    private void copyAssetToFile(Context context, String assetName, File outFile) throws IOException {
        long totalSize = 0;
        try {
            AssetFileDescriptor fd = context.getAssets().openFd(assetName);
            totalSize = fd.getLength();
            fd.close();
        } catch (Exception e) {
            Log.w(TAG, "Could not get asset size", e);
        }

        try (InputStream in = context.getAssets().open(assetName);
             OutputStream out = new FileOutputStream(outFile)) {
            
            byte[] buffer = new byte[8 * 1024]; 
            int read;
            long totalRead = 0;
            int lastProgress = 0;

            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                totalRead += read;

                if (totalSize > 0) {
                    int progress = (int) ((totalRead * 100) / totalSize);
                    if (progress > lastProgress) {
                        notifyModelLoadProgress(progress);
                        lastProgress = progress;
                    }
                }
            }
        }
    }

    public void generateResponse(Character character, LLMCallback callback) {
        if (!isModelLoaded || llmInference == null) {
            callback.onError("Model is loading...");
            return;
        }

        // Prompt formatting for Gemma
        StringBuilder promptBuilder = new StringBuilder();
        // <start_of_turn>user
        // ... prompt ...
        // <end_of_turn>
        // <start_of_turn>model
        
        promptBuilder.append("<start_of_turn>user\n");
        promptBuilder.append("You are " + character.getName() + ". " + character.getDescription() + "\n");
        promptBuilder.append("Personality: " + character.getPersonality() + "\n");
        
        int start = Math.max(0, character.getMessages().size() - 5);
        for (int i = start; i < character.getMessages().size(); i++) {
            Message msg = character.getMessages().get(i);
            promptBuilder.append(msg.isUser() ? "User: " : character.getName() + ": ").append(msg.getText()).append("\n");
        }
        promptBuilder.append("Respond as " + character.getName() + ".\n<end_of_turn>\n<start_of_turn>model\n");
        
        String prompt = promptBuilder.toString();
        Log.d(TAG, "Sending prompt to LLM (Length: " + prompt.length() + ")");

        executorService.execute(() -> {
            try {
                // RUN INFERENCE
                long startTime = System.currentTimeMillis();
                String result = llmInference.generateResponse(prompt);
                long duration = System.currentTimeMillis() - startTime;
                
                Log.d(TAG, "Inference finished in " + duration + "ms. Result length: " + result.length());
                
                String finalResult = result.trim();
                new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(finalResult));

            } catch (Exception e) {
                Log.e(TAG, "Inference Failed", e);
                new Handler(Looper.getMainLooper()).post(() -> callback.onError(e.getMessage()));
            }
        });
    }
}