package com.algorithmvisualizer.algorithms;

import java.util.List;

public abstract class Algorithm {
    protected String name;
    protected String description;
    protected String timeComplexity;
    protected String spaceComplexity;

    public abstract List<AlgorithmStep> generateSteps(int[] array);
    public abstract List<AlgorithmStep> generateSteps(int[] array, int target);

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getTimeComplexity() { return timeComplexity; }
    public String getSpaceComplexity() { return spaceComplexity; }
}
