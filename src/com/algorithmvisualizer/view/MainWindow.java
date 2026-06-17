package com.algorithmvisualizer.view;

import com.algorithmvisualizer.algorithms.Algorithm;
import com.algorithmvisualizer.controller.AnimationController;
import com.algorithmvisualizer.util.InputValidator;
import com.algorithmvisualizer.util.Theme;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainWindow {
    private Stage stage;
    private BorderPane root;
    private AlgorithmSelector algorithmSelector;
    private VisualizerCanvas canvas;
    private ControlPanel controlPanel;
    private AnimationController animationController;

    public MainWindow(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Algorithm Visualizer | Sorting & Searching");
        this.stage.setWidth(1400);
        this.stage.setHeight(900);
        this.stage.setOnCloseRequest(e -> System.exit(0));

        setupUI();
        setupEventHandlers();
    }

    private void setupUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + Theme.CSS_BG_DARK + ";");

        // Left: Algorithm selector (sidebar)
        algorithmSelector = new AlgorithmSelector();
        ScrollPane selectorScroll = new ScrollPane(algorithmSelector.getContainer());
        selectorScroll.setFitToWidth(true);
        selectorScroll.setStyle("-fx-control-inner-background: " + Theme.CSS_BG_DARK + ";");

        VBox sidebarContainer = new VBox();
        sidebarContainer.setStyle(
            "-fx-background-color: " + Theme.CSS_BG_DARK + "; " +
            "-fx-border-color: " + Theme.CSS_BORDER + "; " +
            "-fx-border-width: 0 1 0 0;"
        );
        sidebarContainer.getChildren().add(selectorScroll);
        VBox.setVgrow(selectorScroll, Priority.ALWAYS);
        sidebarContainer.setPrefWidth(320);

        // Center: Canvas
        canvas = new VisualizerCanvas(800, 600);

        VBox canvasContainer = new VBox();
        canvasContainer.setPadding(new Insets(16));
        canvasContainer.setStyle("-fx-background-color: " + Theme.CSS_BG_DARK + ";");
        canvasContainer.getChildren().add(canvas);
        VBox.setVgrow(canvas, Priority.ALWAYS);

        // Bottom: Control panel
        animationController = new AnimationController(canvas);
        controlPanel = new ControlPanel(animationController);

        // Center layout with canvas
        VBox centerLayout = new VBox();
        centerLayout.setStyle("-fx-background-color: " + Theme.CSS_BG_DARK + ";");
        centerLayout.getChildren().addAll(
            canvasContainer,
            controlPanel.getContainer()
        );
        VBox.setVgrow(canvasContainer, Priority.ALWAYS);

        root.setLeft(sidebarContainer);
        root.setCenter(centerLayout);

        // Bind canvas resize to container
        canvas.widthProperty().bind(canvasContainer.widthProperty().subtract(32));
        canvas.heightProperty().bind(canvasContainer.heightProperty().subtract(32));

        Scene scene = new Scene(root);
        stage.setScene(scene);
    }

    private void setupEventHandlers() {
        // Algorithm selection
        algorithmSelector.setOnSelectionChange(() -> {
            Algorithm selected = algorithmSelector.getSelectedAlgorithm();
            if (selected != null) {
                controlPanel.setStatus("✓ " + selected.getName() + " selected. Enter an array and click Visualize.");
                determineIfSearchMode();
            }
        });

        // Visualization
        controlPanel.setOnVisualize(() -> onVisualize());

        // Playback controls
        controlPanel.getPlayButton().setOnAction(e -> animationController.start());
        controlPanel.getPauseButton().setOnAction(e -> animationController.pause());
        controlPanel.getResetButton().setOnAction(e -> {
            animationController.reset();
            canvas.drawInitial(InputValidator.validateAndParse(controlPanel.getArrayInput()),
                    isSearchAlgorithm(algorithmSelector.getSelectedAlgorithm()));
            updateStepCounter();
        });
        controlPanel.getNextButton().setOnAction(e -> {
            animationController.nextStep();
            updateStepCounter();
        });
        controlPanel.getPreviousButton().setOnAction(e -> {
            animationController.previousStep();
            updateStepCounter();
        });

        // Step counter updates
        animationController.setOnStepChange(this::updateStepCounter);
        animationController.setOnComplete(() -> {
            controlPanel.setStatusSuccess("Animation complete!");
            updateStepCounter();
        });
    }

    private void onVisualize() {
        Algorithm algorithm = algorithmSelector.getSelectedAlgorithm();
        if (algorithm == null) {
            controlPanel.setStatusError("Please select an algorithm first.");
            return;
        }

        try {
            String input = controlPanel.getArrayInput();
            int[] array = InputValidator.validateAndParse(input);

            boolean isSearch = isSearchAlgorithm(algorithm);
            animationController.setSearchMode(isSearch);

            if (isSearch) {
                String targetStr = controlPanel.getSearchTarget();
                int target = InputValidator.validateTarget(targetStr, array);
                animationController.setSteps(algorithm.generateSteps(array, target));
            } else {
                animationController.setSteps(algorithm.generateSteps(array));
            }

            canvas.drawInitial(array, isSearch);
            controlPanel.setStatusSuccess(algorithm.getName() + " ready. Click Play or step through.");
            updateStepCounter();

        } catch (IllegalArgumentException e) {
            controlPanel.setStatusError(e.getMessage());
        }
    }

    private boolean isSearchAlgorithm(Algorithm algo) {
        if (algo == null) return false;
        return algo.getName().contains("Search");
    }

    private void determineIfSearchMode() {
        Algorithm algo = algorithmSelector.getSelectedAlgorithm();
        if (isSearchAlgorithm(algo)) {
            controlPanel.setStatus("This is a search algorithm. Enter both an array and a target value.");
        } else {
            controlPanel.setStatus("This is a sorting algorithm. Enter an array to visualize.");
        }
    }

    private void updateStepCounter() {
        int current = animationController.getCurrentStep();
        int total = animationController.getTotalSteps();
        controlPanel.setStepCounter(current, total);
    }

    public void show() {
        stage.show();
    }
}
