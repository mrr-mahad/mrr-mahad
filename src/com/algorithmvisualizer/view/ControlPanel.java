package com.algorithmvisualizer.view;

import com.algorithmvisualizer.controller.AnimationController;
import com.algorithmvisualizer.util.InputValidator;
import com.algorithmvisualizer.util.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ControlPanel {
    private BorderPane container;
    private TextField arrayInputField;
    private TextField searchTargetField;
    private Label statusLabel;
    private Label stepCounterLabel;
    private Button playButton;
    private Button pauseButton;
    private Button resetButton;
    private Button previousButton;
    private Button nextButton;
    private Slider speedSlider;
    private Button visualizeButton;
    private Runnable onVisualize;
    private AnimationController animationController;

    public ControlPanel(AnimationController animationController) {
        this.animationController = animationController;
        container = createControlPanel();
    }

    private BorderPane createControlPanel() {
        BorderPane main = new BorderPane();
        main.setStyle("-fx-background-color: " + Theme.CSS_BG_DARK + ";");

        // Top: Array input section
        VBox inputSection = createInputSection();
        main.setTop(inputSection);

        // Center: Playback controls
        HBox playbackSection = createPlaybackSection();
        main.setCenter(playbackSection);

        // Bottom: Status bar
        HBox statusSection = createStatusSection();
        main.setBottom(statusSection);

        return main;
    }

    private VBox createInputSection() {
        VBox section = new VBox(10);
        section.setStyle("-fx-padding: 16; -fx-border-color: " + Theme.CSS_BORDER + "; -fx-border-width: 0 0 1 0;");

        // Array input
        Label arrayLabel = new Label("ENTER ARRAY VALUES");
        arrayLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        arrayLabel.setTextFill(Theme.ACCENT);

        arrayInputField = new TextField();
        arrayInputField.setPromptText("e.g., 64, 25, 12, 22, 11");
        arrayInputField.setStyle(createTextFieldStyle());
        arrayInputField.setFont(Font.font("Monospace", 12));

        // Target input for searching
        Label targetLabel = new Label("SEARCH TARGET (for search algorithms)");
        targetLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        targetLabel.setTextFill(Theme.ACCENT);

        searchTargetField = new TextField();
        searchTargetField.setPromptText("Enter the value to search for");
        searchTargetField.setStyle(createTextFieldStyle());
        searchTargetField.setFont(Font.font("Monospace", 12));
        searchTargetField.setMaxWidth(200);

        // Buttons
        HBox buttonBox = new HBox(8);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        visualizeButton = createButton("▶ VISUALIZE", Theme.CSS_GREEN);
        Button randomButton = createButton("🔀 RANDOM", Theme.CSS_BLUE);
        Button clearButton = createButton("✕ CLEAR", Theme.CSS_RED);

        randomButton.setOnAction(e -> generateRandomArray());
        clearButton.setOnAction(e -> arrayInputField.clear());
        visualizeButton.setOnAction(e -> {
            if (onVisualize != null) onVisualize.run();
        });

        buttonBox.getChildren().addAll(visualizeButton, randomButton, clearButton);

        section.getChildren().addAll(
            arrayLabel, arrayInputField,
            new Separator(), // visual divider
            targetLabel, searchTargetField,
            buttonBox
        );

        return section;
    }

    private HBox createPlaybackSection() {
        HBox section = new HBox(12);
        section.setStyle("-fx-padding: 12; -fx-alignment: center-left;");

        // Playback buttons
        previousButton = createIconButton("⏮", 32);
        playButton = createIconButton("▶", 40);
        pauseButton = createIconButton("⏸", 40);
        nextButton = createIconButton("⏭", 32);
        resetButton = createIconButton("⟲", 32);

        playButton.setStyle(playButton.getStyle() + "-fx-text-fill: " + Theme.CSS_GREEN + ";");
        pauseButton.setStyle(pauseButton.getStyle() + "-fx-text-fill: " + Theme.CSS_YELLOW + ";");

        // Speed control
        Label speedLabel = new Label("Speed:");
        speedLabel.setFont(Font.font("Segoe UI", 11));
        speedLabel.setTextFill(Theme.TEXT_PRIMARY);

        speedSlider = new Slider(1, 3, 2);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(1);
        speedSlider.setMinorTickCount(0);
        speedSlider.setSnapToTicks(true);
        speedSlider.setPrefWidth(120);
        speedSlider.setStyle("-fx-control-inner-background: " + Theme.CSS_BG_PANEL + ";");
        speedSlider.valueProperty().addListener((obs, oldV, newV) -> {
            animationController.setSpeed(newV.intValue());
        });

        Label speedValueLabel = new Label("Medium");
        speedValueLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 10));
        speedValueLabel.setTextFill(Theme.ACCENT);
        speedValueLabel.setPrefWidth(50);
        speedSlider.valueProperty().addListener((obs, oldV, newV) -> {
            String speed = switch (newV.intValue()) {
                case 1 -> "Slow";
                case 3 -> "Fast";
                default -> "Medium";
            };
            speedValueLabel.setText(speed);
        });

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Step counter
        stepCounterLabel = new Label("Step: 0/0");
        stepCounterLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        stepCounterLabel.setTextFill(Theme.ACCENT);

        section.getChildren().addAll(
            previousButton, playButton, pauseButton, nextButton, resetButton,
            new Separator(),
            speedLabel, speedSlider, speedValueLabel,
            spacer,
            stepCounterLabel
        );

        return section;
    }

    private HBox createStatusSection() {
        HBox section = new HBox(12);
        section.setStyle(
            "-fx-padding: 12; " +
            "-fx-background-color: " + Theme.CSS_BG_PANEL + "; " +
            "-fx-border-color: " + Theme.CSS_BORDER + "; " +
            "-fx-border-width: 1 0 0 0;"
        );
        section.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Ready. Select an algorithm and enter an array to begin.");
        statusLabel.setFont(Font.font("Segoe UI", 11));
        statusLabel.setTextFill(Theme.TEXT_SECONDARY);
        statusLabel.setWrapText(true);

        section.getChildren().add(statusLabel);
        return section;
    }

    private String createTextFieldStyle() {
        return
            "-fx-background-color: " + Theme.CSS_BG_PANEL + "; " +
            "-fx-text-fill: " + Theme.CSS_TEXT + "; " +
            "-fx-padding: 10; " +
            "-fx-border-color: " + Theme.CSS_BORDER + "; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 4; " +
            "-fx-prompt-text-fill: " + Theme.CSS_TEXT_SEC + "; " +
            "-fx-font-family: 'Monospace';";
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        btn.setStyle(
            "-fx-background-color: " + color + "; " +
            "-fx-text-fill: " + Theme.CSS_TEXT + "; " +
            "-fx-padding: 8 16; " +
            "-fx-border-radius: 4; " +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-opacity: 0.8;"));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace("-fx-opacity: 0.8;", "")));
        return btn;
    }

    private Button createIconButton(String icon, double size) {
        Button btn = new Button(icon);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, size * 0.5));
        btn.setPrefWidth(size);
        btn.setPrefHeight(size);
        btn.setStyle(
            "-fx-background-color: " + Theme.CSS_BG_PANEL + "; " +
            "-fx-text-fill: " + Theme.CSS_TEXT + "; " +
            "-fx-border-color: " + Theme.CSS_BORDER + "; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 4; " +
            "-fx-padding: 0; " +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-background-color: " + Theme.CSS_BG_CARD + ";"));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace("-fx-background-color: " + Theme.CSS_BG_CARD + ";", "")));
        return btn;
    }

    private void generateRandomArray() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            if (i > 0) sb.append(", ");
            sb.append((int)(Math.random() * 100) + 1);
        }
        arrayInputField.setText(sb.toString());
    }

    public String getArrayInput() {
        return arrayInputField.getText();
    }

    public String getSearchTarget() {
        return searchTargetField.getText();
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Theme.TEXT_SECONDARY);
    }

    public void setStatusError(String message) {
        statusLabel.setText("⚠ " + message);
        statusLabel.setTextFill(Theme.BAR_SWAP);
    }

    public void setStatusSuccess(String message) {
        statusLabel.setText("✓ " + message);
        statusLabel.setTextFill(Theme.BAR_SORTED);
    }

    public void setStepCounter(int current, int total) {
        stepCounterLabel.setText("Step: " + current + "/" + total);
    }

    public Button getPlayButton() { return playButton; }
    public Button getPauseButton() { return pauseButton; }
    public Button getResetButton() { return resetButton; }
    public Button getNextButton() { return nextButton; }
    public Button getPreviousButton() { return previousButton; }

    public void setOnVisualize(Runnable callback) {
        this.onVisualize = callback;
    }

    public BorderPane getContainer() {
        return container;
    }

    public void reset() {
        arrayInputField.clear();
        searchTargetField.clear();
        setStatus("Ready. Select an algorithm and enter an array to begin.");
    }
}
