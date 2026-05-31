package com.example.lab3.Controller;

import com.example.lab3.Model.Model;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;

public class Controller {

    @FXML private ScrollPane imageScrollPane;
    @FXML private ImageView imageView;
    @FXML private Label fileNameLabel;
    @FXML private Label positionLabel;
    @FXML private Label zoomLabel;
    @FXML private Button btnPrevious;
    @FXML private Button btnNext;
    @FXML private Button btnFirst;
    @FXML private Button btnLast;
    @FXML private Button btnOpenDirectory;
    @FXML private Button btnMetadata;
    @FXML private Button btnZoomIn;
    @FXML private Button btnZoomOut;
    @FXML private Button btnZoomReset;
    @FXML private Slider zoomSlider;

    private final Model model;
    private Stage primaryStage;
    private boolean isUpdatingZoom = false;

    private double anchorX, anchorY;
    private double initialHvalue, initialVvalue;
    private boolean isPanning = false;

    private double originalImageWidth = 0;
    private double originalImageHeight = 0;

    public Controller() {
        this.model = new Model();
    }

    @FXML
    public void initialize() {
        bindModelToView();
        setupZoomSlider();
        setupScrollPane();
        setupPanning();
    }

    private void bindModelToView() {
        model.currentImageProperty().addListener((obs, oldImg, newImg) -> {
            imageView.setImage(newImg);
            if (newImg != null) {
                originalImageWidth = newImg.getWidth();
                originalImageHeight = newImg.getHeight();

                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);

                applyZoom();

                imageScrollPane.setHvalue(0.5);
                imageScrollPane.setVvalue(0.5);
            } else {
                originalImageWidth = 0;
                originalImageHeight = 0;
            }
        });

        fileNameLabel.textProperty().bind(model.currentFileNameProperty());
        positionLabel.textProperty().bind(
                model.currentIndexProperty().add(1).asString()
                        .concat(" / ")
                        .concat(model.totalImagesProperty().asString())
        );

        zoomLabel.textProperty().bind(
                model.zoomLevelProperty().multiply(100).asString("%.0f%%")
        );

        model.zoomLevelProperty().addListener((obs, oldVal, newVal) -> {
            if (!isUpdatingZoom) {
                applyZoom();
                updateZoomSlider();
            }
        });
    }

    private void setupZoomSlider() {
        if (zoomSlider != null) {
            zoomSlider.setMin(model.getMinZoom());
            zoomSlider.setMax(model.getMaxZoom());
            zoomSlider.setValue(1.0);
            zoomSlider.setBlockIncrement(0.25);

            zoomSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                isUpdatingZoom = true;
                double newZoom = newVal.doubleValue();
                model.setZoom(newZoom);
                applyZoom();
                isUpdatingZoom = false;
            });
        }
    }

    private void updateZoomSlider() {
        if (zoomSlider != null && !isUpdatingZoom) {
            zoomSlider.setValue(model.getZoomLevel());
        }
    }

    private void applyZoom() {
        if (imageView.getImage() != null && originalImageWidth > 0) {
            double zoom = model.getZoomLevel();

            double newWidth = originalImageWidth * zoom;
            double newHeight = originalImageHeight * zoom;

            imageView.setFitWidth(newWidth);
            imageView.setFitHeight(newHeight);

            imageView.setScaleX(1.0);
            imageView.setScaleY(1.0);
        }
    }

    private void setupScrollPane() {
        if (imageScrollPane != null) {
            imageScrollPane.setFitToWidth(false);
            imageScrollPane.setFitToHeight(false);
            imageScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            imageScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            imageScrollPane.setPannable(false);
        }
    }

    private void setupPanning() {
        if (imageView == null || imageScrollPane == null) return;

        imageView.setOnMousePressed(this::onMousePressed);
        imageView.setOnMouseDragged(this::onMouseDragged);
        imageView.setOnMouseReleased(this::onMouseReleased);
        imageView.setOnMouseExited(this::onMouseReleased);
    }

    private void onMousePressed(MouseEvent e) {
        if (e.getButton() == MouseButton.MIDDLE || e.getButton() == MouseButton.PRIMARY) {
            anchorX = e.getSceneX();
            anchorY = e.getSceneY();
            initialHvalue = imageScrollPane.getHvalue();
            initialVvalue = imageScrollPane.getVvalue();
            isPanning = true;
            imageView.setCursor(javafx.scene.Cursor.CLOSED_HAND);
            e.consume();
        }
    }

    private void onMouseDragged(MouseEvent e) {
        if (!isPanning) return;

        double deltaX = e.getSceneX() - anchorX;
        double deltaY = e.getSceneY() - anchorY;

        double contentWidth = imageScrollPane.getContent().getBoundsInLocal().getWidth();
        double contentHeight = imageScrollPane.getContent().getBoundsInLocal().getHeight();

        double viewportWidth = imageScrollPane.getViewportBounds().getWidth();
        double viewportHeight = imageScrollPane.getViewportBounds().getHeight();

        if (contentWidth > viewportWidth) {
            double hDelta = deltaX / (contentWidth - viewportWidth);
            imageScrollPane.setHvalue(initialHvalue - hDelta);
        }

        if (contentHeight > viewportHeight) {
            double vDelta = deltaY / (contentHeight - viewportHeight);
            imageScrollPane.setVvalue(initialVvalue - vDelta);
        }

        e.consume();
    }

    private void onMouseReleased(MouseEvent e) {
        if (isPanning) {
            isPanning = false;
            imageView.setCursor(javafx.scene.Cursor.DEFAULT);
            e.consume();
        }
    }

    @FXML
    private void handleOpenDirectory() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Выберите папку с изображениями");
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        File selectedDir = directoryChooser.showDialog(primaryStage);
        if (selectedDir != null) {
            model.loadDirectory(selectedDir);
            resetZoomControls();
        }
    }

    @FXML private void handlePrevious() { model.previous(); }
    @FXML private void handleNext() { model.next(); }
    @FXML private void handleFirst() { model.goToIndex(0); }
    @FXML private void handleLast() {
        if (model.getTotalImages() > 0) {
            model.goToIndex(model.getTotalImages() - 1);
        }
    }

    @FXML
    private void handleShowMetadata() {
        if (!model.hasMetadata()) {
            showAlert(Alert.AlertType.WARNING, "Нет данных",
                    "Метаданные недоступны", "Сначала откройте изображение.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Метаданные");
        alert.setHeaderText(model.getCurrentFileName());
        TextArea textArea = new TextArea(model.getImageMetadata());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }

    @FXML private void handleZoomIn() {
        model.zoomIn();
        applyZoom();
    }

    @FXML private void handleZoomOut() {
        model.zoomOut();
        applyZoom();
    }

    @FXML
    private void handleZoomReset() {
        model.resetZoom();
        applyZoom();
        if (imageScrollPane != null) {
            imageScrollPane.setHvalue(0.5);
            imageScrollPane.setVvalue(0.5);
        }
    }

    private void resetZoomControls() {
        model.resetZoom();
        updateZoomSlider();
        applyZoom();
        if (imageScrollPane != null) {
            imageScrollPane.setHvalue(0.5);
            imageScrollPane.setVvalue(0.5);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }
    public void loadDirectoryProgrammatically(File directory) { model.loadDirectory(directory); }
    public Model getModel() { return model; }
}