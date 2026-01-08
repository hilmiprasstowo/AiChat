package com.example.chatai.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class ImageUtils {

    public static String saveImageToInternalStorage(Context context, Uri uri) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            
            File directory = context.getDir("character_images", Context.MODE_PRIVATE);
            String fileName = "img_" + UUID.randomUUID().toString() + ".jpg";
            File file = new File(directory, fileName);
            
            FileOutputStream fos = new FileOutputStream(file);
            // Compress to JPEG, 80% quality
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();
            inputStream.close();
            
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}