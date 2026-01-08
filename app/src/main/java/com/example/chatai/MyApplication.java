package com.example.chatai;

import android.app.Application;
import com.example.chatai.data.DataRepository;
import com.example.chatai.network.LLMService;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Repository with Context
        DataRepository.getInstance(this);
        
        // Initialize LLM Service (Start copying model if needed)
        LLMService.getInstance().setupModel(this);
    }
}