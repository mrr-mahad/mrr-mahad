package com.algorithmvisualizer.controller;

import com.algorithmvisualizer.algorithms.AlgorithmStep;
import com.algorithmvisualizer.view.VisualizerCanvas;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.List;

public class AnimationController {
    private List<AlgorithmStep> steps;
    private VisualizerCanvas canvas;
    private int currentStepIndex = 0;
    private Timeline timeline;
    private int speed = 1;  // 1=slow, 2=medium, 3=fast
    private boolean isPaused = false;
    private Runnable onStepChange;
    private Runnable onComplete;
    private boolean isSearchMode = false;

    public AnimationController(VisualizerCanvas canvas) {
        this.canvas = canvas;
    }

    public void setSteps(List<AlgorithmStep> steps) {
        this.steps = steps;
        this.currentStepIndex = 0;
        this.isPaused = false;
        stopAnimation();
    }

    public void setSearchMode(boolean searchMode) {
        this.isSearchMode = searchMode;
    }

    public void start() {
        if (steps == null || steps.isEmpty()) return;
        isPaused = false;
        playNextStep();
    }

    public void pause() {
        isPaused = true;
        if (timeline != null) timeline.stop();
    }

    public void resume() {
        if (currentStepIndex < steps.size()) {
            isPaused = false;
            playNextStep();
        }
    }

    public void reset() {
        stopAnimation();
        currentStepIndex = 0;
        isPaused = false;
        if (steps != null && !steps.isEmpty()) {
            canvas.drawStep(steps.get(0), isSearchMode);
        }
        if (onStepChange != null) onStepChange.run();
    }

    public void nextStep() {
        if (currentStepIndex < steps.size()) {
            canvas.drawStep(steps.get(currentStepIndex), isSearchMode);
            currentStepIndex++;
            if (onStepChange != null) onStepChange.run();
        }
    }

    public void previousStep() {
        if (currentStepIndex > 0) {
            currentStepIndex--;
            canvas.drawStep(steps.get(currentStepIndex), isSearchMode);
            if (onStepChange != null) onStepChange.run();
        }
    }

    public void setSpeed(int speedLevel) {
        this.speed = speedLevel;  // 1=slow(1500ms), 2=medium(800ms), 3=fast(300ms)
    }

    private void playNextStep() {
        if (currentStepIndex >= steps.size()) {
            if (onComplete != null) onComplete.run();
            canvas.markAllSorted();
            return;
        }

        if (timeline != null) timeline.stop();

        AlgorithmStep step = steps.get(currentStepIndex);
        canvas.drawStep(step, isSearchMode);
        currentStepIndex++;
        if (onStepChange != null) onStepChange.run();

        int delayMs = getDelayFromSpeed();
        timeline = new Timeline(
            new KeyFrame(Duration.millis(delayMs), event -> {
                if (!isPaused) playNextStep();
            })
        );
        timeline.play();
    }

    private int getDelayFromSpeed() {
        return switch (speed) {
            case 1 -> 1500;  // Slow
            case 3 -> 300;   // Fast
            default -> 800;  // Medium
        };
    }

    public void stopAnimation() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    public int getCurrentStep() {
        return currentStepIndex;
    }

    public int getTotalSteps() {
        return steps != null ? steps.size() : 0;
    }

    public AlgorithmStep getStepAt(int index) {
        if (steps != null && index >= 0 && index < steps.size()) {
            return steps.get(index);
        }
        return null;
    }

    public void setOnStepChange(Runnable callback) {
        this.onStepChange = callback;
    }

    public void setOnComplete(Runnable callback) {
        this.onComplete = callback;
    }

    public boolean isPaused() {
        return isPaused;
    }
}
