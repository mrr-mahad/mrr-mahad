package com.algorithmvisualizer.algorithms;

import java.util.Arrays;

public class AlgorithmStep {
    public enum StepType {
        COMPARE, SWAP, FOUND, NOT_FOUND, PIVOT, SORTED, SEARCH_RANGE, CURRENT, MIN_FOUND, IDLE
    }

    private int[] arrayState;
    private int[] highlightIndices;
    private StepType stepType;
    private String description;
    private int comparisons;
    private int swaps;

    // For searching
    private int low = -1;
    private int high = -1;
    private int mid = -1;
    private int target = -1;

    public AlgorithmStep(int[] arrayState, int[] highlightIndices, StepType stepType, String description, int comparisons, int swaps) {
        this.arrayState = Arrays.copyOf(arrayState, arrayState.length);
        this.highlightIndices = Arrays.copyOf(highlightIndices, highlightIndices.length);
        this.stepType = stepType;
        this.description = description;
        this.comparisons = comparisons;
        this.swaps = swaps;
    }

    public int[] getArrayState() { return arrayState; }
    public int[] getHighlightIndices() { return highlightIndices; }
    public StepType getStepType() { return stepType; }
    public String getDescription() { return description; }
    public int getComparisons() { return comparisons; }
    public int getSwaps() { return swaps; }
    public int getLow() { return low; }
    public int getHigh() { return high; }
    public int getMid() { return mid; }
    public int getTarget() { return target; }

    public void setSearchRange(int low, int high, int mid) {
        this.low = low;
        this.high = high;
        this.mid = mid;
    }

    public void setTarget(int target) {
        this.target = target;
    }
}
