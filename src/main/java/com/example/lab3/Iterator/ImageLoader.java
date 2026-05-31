package com.example.lab3.Iterator;

import javafx.scene.image.Image;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageLoader {
    public static Image loadFromFile(File file) {
        if (file == null || !file.exists() || !file.canRead()) {
            throw new IllegalArgumentException("Invalid file: " + file);
        }

        try (InputStream input = new FileInputStream(file)) {
            return new Image(input, 0, 0, true, true);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load image: " + file.getAbsolutePath(), e);
        }
    }

    public static Image loadFromResource(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Resource path cannot be null or empty");
        }

        String resourcePath = path.startsWith("/") ? path : "/" + path;

        try (InputStream input = ImageLoader.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalArgumentException("Resource not found: " + path);
            }
            return new Image(input, 0, 0, true, true);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load image from resource: " + path, e);
        }
    }
}
