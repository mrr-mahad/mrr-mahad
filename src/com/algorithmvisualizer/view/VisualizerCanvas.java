package com.algorithmvisualizer.view;

import com.algorithmvisualizer.algorithms.AlgorithmStep;
import com.algorithmvisualizer.util.Theme;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class VisualizerCanvas extends Canvas {

    private int[] currentArray;
    private AlgorithmStep currentStep;
    private boolean isSearchMode = false;
    private int[] sortedIndices = new int[0];

    public VisualizerCanvas(double width, double height) {
        super(width, height);
        drawEmpty();
    }

    public void drawEmpty() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        gc.setFill(Theme.BG_CARD);
        gc.fillRect(0, 0, w, h);

        gc.setFill(Theme.TEXT_SECONDARY);
        gc.setFont(Font.font("Monospace", FontWeight.NORMAL, 15));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Enter an array and press Visualize to begin", w / 2, h / 2);
    }

    public void drawStep(AlgorithmStep step, boolean searchMode) {
        this.currentStep = step;
        this.isSearchMode = searchMode;
        this.currentArray = step.getArrayState();
        render();
    }

    public void drawInitial(int[] array, boolean searchMode) {
        this.currentArray = array;
        this.currentStep = null;
        this.isSearchMode = searchMode;
        this.sortedIndices = new int[0];
        render();
    }

    public void markAllSorted() {
        if (currentArray != null) {
            sortedIndices = new int[currentArray.length];
            for (int i = 0; i < currentArray.length; i++) sortedIndices[i] = i;
            render();
        }
    }

    private void render() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Background
        gc.setFill(Theme.BG_CARD);
        gc.fillRect(0, 0, w, h);

        if (currentArray == null || currentArray.length == 0) {
            drawEmpty();
            return;
        }

        int n = currentArray.length;
        int maxVal = Arrays.stream(currentArray).max().getAsInt();

        double padding = 24;
        double labelHeight = 28;
        double availW = w - padding * 2;
        double availH = h - padding * 2 - labelHeight;

        double gap = Math.max(3, 6 - n / 5.0);
        double barW = (availW - gap * (n - 1)) / n;

        // Determine highlight sets
        Set<Integer> compareSet = new HashSet<>();
        Set<Integer> swapSet = new HashSet<>();
        Set<Integer> sortedSet = new HashSet<>();
        Set<Integer> foundSet = new HashSet<>();
        Set<Integer> rangeSet = new HashSet<>();
        Set<Integer> midSet = new HashSet<>();
        Set<Integer> minSet = new HashSet<>();

        // Persistent sorted tracking
        for (int idx : sortedIndices) sortedSet.add(idx);

        if (currentStep != null) {
            int[] hi = currentStep.getHighlightIndices();
            AlgorithmStep.StepType type = currentStep.getStepType();

            if (type == AlgorithmStep.StepType.SORTED) {
                for (int idx : hi) sortedSet.add(idx);
                this.sortedIndices = sortedSet.stream().mapToInt(i -> i).toArray();
                if (hi.length == 0) {
                    // fully sorted
                    for (int i = 0; i < n; i++) sortedSet.add(i);
                }
            } else if (type == AlgorithmStep.StepType.COMPARE) {
                if (isSearchMode) {
                    int low = currentStep.getLow();
                    int high = currentStep.getHigh();
                    int mid = currentStep.getMid();
                    for (int i = low; i <= high; i++) rangeSet.add(i);
                    if (mid >= 0) midSet.add(mid);
                } else {
                    for (int idx : hi) compareSet.add(idx);
                }
            } else if (type == AlgorithmStep.StepType.SWAP) {
                for (int idx : hi) swapSet.add(idx);
            } else if (type == AlgorithmStep.StepType.FOUND) {
                for (int idx : hi) foundSet.add(idx);
            } else if (type == AlgorithmStep.StepType.SEARCH_RANGE) {
                int low = currentStep.getLow();
                int high = currentStep.getHigh();
                int mid = currentStep.getMid();
                for (int i = low; i <= high; i++) rangeSet.add(i);
                if (mid >= 0) midSet.add(mid);
            } else if (type == AlgorithmStep.StepType.MIN_FOUND) {
                for (int idx : hi) minSet.add(idx);
            }
        }

        for (int i = 0; i < n; i++) {
            double barH = (currentArray[i] / (double) maxVal) * availH;
            double x = padding + i * (barW + gap);
            double y = padding + availH - barH;

            // Determine color
            Color barColor;
            if (foundSet.contains(i)) {
                barColor = Theme.BAR_FOUND;
            } else if (swapSet.contains(i)) {
                barColor = Theme.BAR_SWAP;
            } else if (midSet.contains(i)) {
                barColor = Theme.BAR_MID;
            } else if (compareSet.contains(i)) {
                barColor = Theme.BAR_COMPARE;
            } else if (minSet.contains(i)) {
                barColor = Theme.BAR_MINFOUND;
            } else if (sortedSet.contains(i)) {
                barColor = Theme.BAR_SORTED;
            } else if (rangeSet.contains(i)) {
                barColor = Theme.BAR_RANGE;
            } else {
                barColor = Theme.BAR_DEFAULT;
            }

            // Draw glow effect for highlighted bars
            boolean isHighlighted = foundSet.contains(i) || swapSet.contains(i)
                    || compareSet.contains(i) || midSet.contains(i) || minSet.contains(i);
            if (isHighlighted) {
                gc.setFill(Color.color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 0.15));
                gc.fillRoundRect(x - 3, y - 3, barW + 6, barH + 6, 6, 6);
            }

            // Bar
            gc.setFill(barColor);
            double radius = Math.min(5, barW / 4);
            gc.fillRoundRect(x, y, barW, barH, radius, radius);

            // Top cap accent
            gc.setFill(barColor.brighter());
            gc.fillRect(x, y, barW, Math.min(3, barH));

            // Value label
            if (barW >= 18) {
                gc.setFill(Theme.TEXT_PRIMARY);
                gc.setFont(Font.font("Monospace", FontWeight.BOLD, Math.max(9, Math.min(13, barW * 0.55))));
                gc.setTextAlign(TextAlignment.CENTER);
                double labelY = y - 6;
                if (labelY < padding + 14) labelY = y + barH / 2 + 5;
                gc.fillText(String.valueOf(currentArray[i]), x + barW / 2, labelY);
            }

            // Index label
            gc.setFill(Theme.TEXT_SECONDARY);
            gc.setFont(Font.font("Monospace", FontWeight.NORMAL, Math.max(8, Math.min(11, barW * 0.45))));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(String.valueOf(i), x + barW / 2, h - padding / 2 + 2);
        }

        // Search range indicators
        if (isSearchMode && currentStep != null) {
            int low = currentStep.getLow();
            int high = currentStep.getHigh();
            int mid = currentStep.getMid();

            if (low >= 0 && high >= 0 && low < n && high < n) {
                // Draw L / M / H labels
                double markerY = h - padding / 2 + 14;
                gc.setFont(Font.font("Monospace", FontWeight.BOLD, 9));

                double xL = padding + low * (barW + gap) + barW / 2;
                gc.setFill(Theme.ACCENT);
                gc.fillText("L", xL, markerY);

                double xH = padding + high * (barW + gap) + barW / 2;
                gc.fillText("H", xH, markerY);

                if (mid >= 0 && mid < n) {
                    double xM = padding + mid * (barW + gap) + barW / 2;
                    gc.setFill(Theme.BAR_MID);
                    gc.fillText("M", xM, markerY);
                }
            }
        }
    }

    public void resize(double width, double height) {
        setWidth(width);
        setHeight(height);
        if (currentArray != null) render();
        else drawEmpty();
    }
}
