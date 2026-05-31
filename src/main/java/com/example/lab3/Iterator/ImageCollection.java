package com.example.lab3.Iterator;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Arrays;
import java.util.NoSuchElementException;

public class ImageCollection implements Aggregate {
    private File[] files;
    private static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp"};

    public ImageCollection(File directory) {
        if (directory == null || !directory.isDirectory()) {
            this.files = new File[0];
            return;
        }
        FilenameFilter imageFilter = (dir, name) -> {
            String lowerName = name.toLowerCase();
            for (String ext : IMAGE_EXTENSIONS) {
                if (lowerName.endsWith(ext)) {
                    return true;
                }
            }
            return false;
        };
        this.files = directory.listFiles(imageFilter);
        if (this.files == null) {
            this.files = new File[0];
        }
        Arrays.sort(this.files);

    }

    public Iterator getIterator() {
        return new ImageFileIterator();
    }

    public File getFile(int index) {
        if (index < 0 || index >= files.length) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + files.length);
        }
        return files[index];
    }

    public int size() {
        return files.length;
    }

    private class ImageFileIterator implements Iterator {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < size();
        }

        @Override
        public Object next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more images in collection");
            }
            return files[currentIndex+2];
        }

        @Override
        public Object preview() {
            if (!hasNext()) {
                return null;
            }
            return files[currentIndex-1];
        }

        public boolean haspreview() {
            return currentIndex < files.length;
        }


        public void reset() {
            currentIndex = 0;
        }

        public int getCurrentIndex() {
            return currentIndex;
        }
    }
}

