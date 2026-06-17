package com.algorithmvisualizer.view;

import com.algorithmvisualizer.algorithms.*;
import com.algorithmvisualizer.util.Theme;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashMap;
import java.util.Map;

public class AlgorithmSelector {
    private VBox container;
    private Map<String, Algorithm> algorithms;
    private Algorithm selectedAlgorithm;
    private Runnable onSelectionChange;

    public AlgorithmSelector() {
        algorithms = new HashMap<>();
        algorithms.put("Bubble Sort", new BubbleSort());
        algorithms.put("Selection Sort", new SelectionSort());
        algorithms.put("Linear Search", new LinearSearch());
        algorithms.put("Binary Search", new BinarySearch());

        container = createSelectorUI();
    }

    private VBox createSelectorUI() {
        VBox main = new VBox(12);
        main.setStyle("-fx-background-color: " + Theme.CSS_BG_DARK + ";");
        main.setPadding(new Insets(20));

        Label title = new Label("Algorithms");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Theme.TEXT_PRIMARY);

        Label subtitle = new Label("SELECT AN ALGORITHM TO VISUALIZE");
        subtitle.setFont(Font.font("Monospace", FontWeight.NORMAL, 10));
        subtitle.setTextFill(Theme.TEXT_SECONDARY);

        VBox sortingSection = createSection("SORTING", new String[]{"Bubble Sort", "Selection Sort"});
        VBox searchingSection = createSection("SEARCHING", new String[]{"Linear Search", "Binary Search"});

        ScrollPane scroll = new ScrollPane(sortingSection);
        scroll.setStyle("-fx-control-inner-background: " + Theme.CSS_BG_DARK + "; -fx-padding: 0;");
        scroll.setFitToWidth(true);

        main.getChildren().addAll(title, subtitle, sortingSection, searchingSection);
        return main;
    }

    private VBox createSection(String title, String[] algNames) {
        VBox section = new VBox(8);
        section.setStyle("-fx-padding: 0;");

        Label sectionLabel = new Label(title);
        sectionLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
        sectionLabel.setTextFill(Theme.ACCENT);
        sectionLabel.setStyle("-fx-padding: 8 0 4 0;");

        VBox cards = new VBox(8);
        for (String name : algNames) {
            cards.getChildren().add(createAlgorithmCard(name, algorithms.get(name)));
        }

        section.getChildren().addAll(sectionLabel, cards);
        return section;
    }

    private BorderPane createAlgorithmCard(String name, Algorithm algo) {
        BorderPane card = new BorderPane();
        card.setStyle(
            "-fx-background-color: " + Theme.CSS_BG_CARD + "; " +
            "-fx-border-color: " + Theme.CSS_BORDER + "; " +
            "-fx-border-width: 1; " +
            "-fx-padding: 12; " +
            "-fx-border-radius: 6; " +
            "-fx-cursor: hand;"
        );

        VBox left = new VBox(4);
        Label algName = new Label(name);
        algName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        algName.setTextFill(Theme.TEXT_PRIMARY);

        Label description = new Label(algo.getDescription());
        description.setFont(Font.font("Segoe UI", 10));
        description.setTextFill(Theme.TEXT_SECONDARY);
        description.setWrapText(true);

        HBox complexity = new HBox(16);
        complexity.setStyle("-fx-padding: 8 0 0 0;");

        Label timeLabel = new Label("Time: " + algo.getTimeComplexity());
        timeLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 9));
        timeLabel.setTextFill(Theme.ACCENT);

        Label spaceLabel = new Label("Space: " + algo.getSpaceComplexity());
        spaceLabel.setFont(Font.font("Monospace", FontWeight.BOLD, 9));
        spaceLabel.setTextFill(Theme.ACCENT);

        complexity.getChildren().addAll(timeLabel, spaceLabel);
        left.getChildren().addAll(algName, description, complexity);

        card.setCenter(left);

        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + Theme.CSS_BG_CARD + "; " +
                "-fx-border-color: " + Theme.CSS_ACCENT + "; " +
                "-fx-border-width: 2; " +
                "-fx-padding: 12; " +
                "-fx-border-radius: 6; " +
                "-fx-cursor: hand;"
            );
        });

        card.setOnMouseExited(e -> {
            if (!name.equals(selectedAlgorithm != null ? selectedAlgorithm.getName() : "")) {
                card.setStyle(
                    "-fx-background-color: " + Theme.CSS_BG_CARD + "; " +
                    "-fx-border-color: " + Theme.CSS_BORDER + "; " +
                    "-fx-border-width: 1; " +
                    "-fx-padding: 12; " +
                    "-fx-border-radius: 6; " +
                    "-fx-cursor: hand;"
                );
            }
        });

        card.setOnMouseClicked(e -> {
            selectedAlgorithm = algo;
            if (onSelectionChange != null) onSelectionChange.run();
        });

        return card;
    }

    public VBox getContainer() {
        return container;
    }

    public Algorithm getSelectedAlgorithm() {
        return selectedAlgorithm;
    }

    public void setOnSelectionChange(Runnable callback) {
        this.onSelectionChange = callback;
    }

    public void reset() {
        selectedAlgorithm = null;
    }
}
