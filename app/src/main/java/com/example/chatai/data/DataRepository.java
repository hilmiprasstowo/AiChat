package com.example.chatai.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.chatai.model.Character;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class DataRepository {
    private static DataRepository instance;
    private List<Character> characters;
    private static final String PREFS_NAME = "chat_ai_prefs";
    private static final String KEY_CHARACTERS = "characters_data";
    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    private DataRepository(Context context) {
        sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        characters = loadCharactersFromPrefs();
        
        if (characters == null) {
            characters = new ArrayList<>();
        }
    }

    public static synchronized DataRepository getInstance(Context context) {
        if (instance == null) {
            instance = new DataRepository(context);
        }
        return instance;
    }

    // Overload for cases where we know it's initialized (avoid passing null context ideally, but for safety)
    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DataRepository must be initialized with context first");
        }
        return instance;
    }

    private List<Character> loadCharactersFromPrefs() {
        String json = sharedPreferences.getString(KEY_CHARACTERS, null);
        if (json == null) return new ArrayList<>();
        
        Type type = new TypeToken<List<Character>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public void saveCharacters() {
        String json = gson.toJson(characters);
        sharedPreferences.edit().putString(KEY_CHARACTERS, json).apply();
    }

    public List<Character> getCharacters() {
        return characters;
    }

    public void addCharacter(Character character) {
        characters.add(character);
        saveCharacters();
    }

    public void updateCharacter(Character character) {
        // Since we are holding references, the object is already updated in memory.
        // We just need to persist the list.
        saveCharacters();
    }

    public Character getCharacterById(String id) {
        for (Character c : characters) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }
}