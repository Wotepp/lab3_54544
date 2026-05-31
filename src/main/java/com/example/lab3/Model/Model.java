package com.example.lab3.Model;

import com.example.lab3.Iterator.ImageCollection;
import com.example.lab3.Iterator.ImageLoader;
import javafx.beans.property.*;
import javafx.scene.image.Image;

import java.io.File;

public class Model {
    private final ObjectProperty<Image> currentImage = new SimpleObjectProperty<>(null);
    private final StringProperty currentFileName = new SimpleStringProperty("");
    private final IntegerProperty currentIndex = new SimpleIntegerProperty(-1);
    private final IntegerProperty totalImages = new SimpleIntegerProperty(0);
    private final BooleanProperty hasNext = new SimpleBooleanProperty(false);
    private final BooleanProperty hasPrevious = new SimpleBooleanProperty(false);
    private final BooleanProperty hasMetadata = new SimpleBooleanProperty(false);

    private final DoubleProperty zoomLevel = new SimpleDoubleProperty(1.0);
    private static final double MIN_ZOOM = 0.25;
    private static final double MAX_ZOOM = 4.0;
    private static final double ZOOM_STEP = 0.25;

    private ImageCollection imageCollection;
    private com.example.lab3.Iterator.Iterator iterator;
    private File currentFile;

    public void zoomIn() {
        double newZoom = Math.min(zoomLevel.get() + ZOOM_STEP, MAX_ZOOM);
        zoomLevel.set(newZoom);
    }

    public void zoomOut() {
        double newZoom = Math.max(zoomLevel.get() - ZOOM_STEP, MIN_ZOOM);
        zoomLevel.set(newZoom);
    }

    public void resetZoom() {
        zoomLevel.set(1.0);
    }

    public void setZoom(double zoom) {
        zoomLevel.set(Math.max(MIN_ZOOM, Math.min(zoom, MAX_ZOOM)));
    }

    public DoubleProperty zoomLevelProperty() {
        return zoomLevel;
    }

    public double getZoomLevel() {
        return zoomLevel.get();
    }

    public double getMinZoom() { return MIN_ZOOM; }
    public double getMaxZoom() { return MAX_ZOOM; }

    public void loadDirectory(File directory) {
        if (directory == null || !directory.isDirectory()) {
            reset();
            return;
        }

        imageCollection = new ImageCollection(directory);
        iterator = imageCollection.getIterator();

        totalImages.set(imageCollection.size());
        updateNavigationState();

        if (imageCollection.size() > 0) {
            goToIndex(0);
        } else {
            reset();
        }
    }

    public boolean next() {
        if (!hasNext.get() || iterator == null) return false;
        int nextIndex = iterator.getCurrentIndex() ;
        File nextFile = (File) iterator.next();
        loadImage(nextFile);
        currentIndex.set(nextIndex);
        updateNavigationState();
        return true;
    }

    public boolean previous() {
        if (!hasPrevious.get() || iterator == null) return false;
        int prevIndex = currentIndex.get() - 1;
        File prevFile = imageCollection.getFile(prevIndex);
        loadImage(prevFile);
        resetIteratorToIndex(prevIndex);
        currentIndex.set(prevIndex);
        updateNavigationState();
        return true;
    }

    public boolean goToIndex(int index) {
        if (imageCollection == null || index < 0 || index >= imageCollection.size()) {
            return false;
        }
        File file = imageCollection.getFile(index);
        loadImage(file);
        resetIteratorToIndex(index);
        currentIndex.set(index);
        updateNavigationState();
        return true;
    }

    public File previewNextImage() {
        if (iterator == null || !iterator.hasNext()) return null;
        return (File) iterator.preview();
    }

    public boolean canPreviewNext() {
        return iterator != null && iterator.hasNext();
    }

    public void refreshIterator() {
        if (imageCollection != null && currentIndex.get() >= 0) {
            iterator = imageCollection.getIterator();
            resetIteratorToIndex(currentIndex.get());
        }
    }

    public String getImageMetadata() {
        if (currentFile == null || !currentFile.exists()) {
            return "Нет данных";
        }

        StringBuilder metadata = new StringBuilder();
        metadata.append("Имя файла: ").append(currentFile.getName()).append("\n");
        metadata.append("Путь: ").append(currentFile.getAbsolutePath()).append("\n");
        metadata.append("Размер файла: ").append(formatFileSize(currentFile.length())).append("\n");
        metadata.append("Формат: ").append(getFileExtension(currentFile.getName())).append("\n");

        Image img = currentImage.get();
        if (img != null) {
            metadata.append("Ширина: ").append((int) img.getWidth()).append(" px\n");
            metadata.append("Высота: ").append((int) img.getHeight()).append(" px\n");
            metadata.append("Масштаб: ").append(String.format("%.0f%%", zoomLevel.get() * 100)).append("\n");
        }

        metadata.append("Позиция: ").append(currentIndex.get() + 1)
                .append(" из ").append(totalImages.get());

        return metadata.toString();
    }

    public boolean hasMetadata() {
        return currentFile != null && currentFile.exists() && currentImage.get() != null;
    }

    public void reset() {
        currentImage.set(null);
        currentFileName.set("");
        currentIndex.set(-1);
        totalImages.set(0);
        hasNext.set(false);
        hasPrevious.set(false);
        hasMetadata.set(false);
        zoomLevel.set(1.0);
        currentFile = null;
        imageCollection = null;
        iterator = null;
    }

    public ObjectProperty<Image> currentImageProperty() { return currentImage; }
    public Image getCurrentImage() { return currentImage.get(); }

    public StringProperty currentFileNameProperty() { return currentFileName; }
    public String getCurrentFileName() { return currentFileName.get(); }

    public IntegerProperty currentIndexProperty() { return currentIndex; }
    public int getCurrentIndex() { return currentIndex.get(); }

    public IntegerProperty totalImagesProperty() { return totalImages; }
    public int getTotalImages() { return totalImages.get(); }

    public BooleanProperty hasNextProperty() { return hasNext; }
    public boolean getHasNext() { return hasNext.get(); }

    public BooleanProperty hasPreviousProperty() { return hasPrevious; }
    public boolean getHasPrevious() { return hasPrevious.get(); }

    public BooleanProperty hasMetadataProperty() { return hasMetadata; }

    private void loadImage(File file) {
        if (file == null) return;
        try {
            Image image = ImageLoader.loadFromFile(file);
            currentImage.set(image);
            currentFileName.set(file.getName());
            currentFile = file;
            hasMetadata.set(true);
        } catch (Exception e) {
            currentImage.set(null);
            currentFileName.set("Ошибка: " + file.getName());
            currentFile = file;
            hasMetadata.set(false);
            e.printStackTrace();
        }
    }

    private void resetIteratorToIndex(int targetIndex) {
        if (iterator == null || imageCollection == null) return;
        iterator = imageCollection.getIterator();
        for (int i = 0; i < targetIndex && iterator.hasNext(); i++) {
            iterator.next();
        }
    }

    private void updateNavigationState() {
        if (iterator == null) {
            hasNext.set(false);
            hasPrevious.set(false);
            return;
        }
        int current = currentIndex.get();
        hasPrevious.set(current > 0);
        hasNext.set(current < totalImages.get() - 1);
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " Б";
        if (size < 1024 * 1024) return String.format("%.2f КБ", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f МБ", size / (1024.0 * 1024.0));
        return String.format("%.2f ГБ", size / (1024.0 * 1024.0 * 1024.0));
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toUpperCase() : "Неизвестно";
    }
}